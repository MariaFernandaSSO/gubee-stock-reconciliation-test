package com.gubee.stockreconciliation.application.service;

import com.gubee.stockreconciliation.domain.exception.InsufficientStockException;
import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.enums.EventType;
import com.gubee.stockreconciliation.domain.model.Stock;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.model.StockHistory;
import com.gubee.stockreconciliation.domain.port.in.ProcessEventUseCase;
import com.gubee.stockreconciliation.domain.port.out.EventPublisher;
import com.gubee.stockreconciliation.domain.port.out.StockEventRepository;
import com.gubee.stockreconciliation.domain.port.out.StockHistoryRepository;
import com.gubee.stockreconciliation.domain.port.out.StockRepository;
import com.gubee.stockreconciliation.infrastructure.web.dto.EventResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessEventService implements ProcessEventUseCase {

    private final StockRepository stockRepository;
    private final StockEventRepository stockEventRepository;
    private final StockHistoryRepository stockHistoryRepository;
    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    @Retryable
    public EventResponse process(StockEvent event) {
        MDC.put("eventId", event.getEventId());
        MDC.put("accountId", event.getAccountId());
        MDC.put("sku", event.getSku());

        try {
            log.info("Processing event: type={}, eventId={}", event.getEventId(), event.getEventId());

            var existingEvent = stockEventRepository.findByEventId(event.getEventId());
            if (existingEvent.isPresent()) {
                log.info("Event already processed (idempotency): status={}", existingEvent.get().getStatus());
                return EventResponse.builder()
                    .eventId(event.getEventId())
                    .status(EventStatus.IGNORED)
                    .message("Event already processed")
                    .processedAt(Instant.now())
                    .build();
            }

            if (event.isOrderEvent() || event.isMarketplaceRestored()) {
                var duplicate = stockEventRepository.findDuplicate(
                    event.getAccountId(),
                    event.getSku(),
                    event.getExternalOrderId(),
                    event.getMarketplace(),
                    event.getType()
                );
                if (duplicate.isPresent() && duplicate.get().getStatus() == EventStatus.PROCESSED) {
                    log.info("Duplicate logical operation detected: duplicate={}", duplicate.get().getEventId());
                    stockEventRepository.save(
                        event.withStatusAndNotes(
                            EventStatus.DUPLICATE_LOGICAL,
                            "Duplicate logical: " + duplicate.get().getEventId()
                        )
                    );
                    return EventResponse.builder()
                        .eventId(event.getEventId())
                        .status(EventStatus.DUPLICATE_LOGICAL)
                        .message("Duplicate logical operation")
                        .processedAt(Instant.now())
                        .build();
                }
            }

            if (event.getType() == EventType.ORDER_CANCELLED) {
                var orderCreated = stockEventRepository.findProcessedOrderCreated(
                    event.getAccountId(),
                    event.getSku(),
                    event.getExternalOrderId(),
                    event.getMarketplace()
                );
                if (orderCreated.isEmpty()) {
                    log.info("Order cancelled without corresponding order created: marking as PENDING");
                    stockEventRepository.save(event.withStatus(EventStatus.PENDING));
                    return EventResponse.builder()
                        .eventId(event.getEventId())
                        .status(EventStatus.PENDING)
                        .message("Order cancelled without corresponding order created")
                        .processedAt(Instant.now())
                        .build();
                }
            }

            var stock = stockRepository.findByAccountIdAndSkuForUpdate(
                event.getAccountId(),
                event.getSku()
            ).orElse(createNewStock(event.getAccountId(), event.getSku()));

            Stock updatedStock = stock;
            StockEvent processedEvent = event;
            int balanceBefore = stock.getAvailable();

            try {
                switch (event.getType()) {
                    case ORDER_CREATED:
                        updatedStock = stock.debit(event.getQuantity());
                        processedEvent = event.withStatus(EventStatus.PROCESSED);
                        break;

                    case ORDER_CANCELLED:
                        var existingRestoration = stockEventRepository.findProcessedRestorationOrCancellation(
                            event.getAccountId(),
                            event.getSku(),
                            event.getExternalOrderId(),
                            event.getMarketplace(),
                            EventType.MARKETPLACE_STOCK_RESTORED
                        );
                        if (existingRestoration.isPresent()) {
                            log.info("Marketplace already restored this order: marking ORDER_CANCELLED as duplicate");
                            processedEvent = event.withStatusAndNotes(
                                EventStatus.DUPLICATE_LOGICAL,
                                "Marketplace already restored"
                            );
                        } else {
                            updatedStock = stock.credit(event.getQuantity());
                            processedEvent = event.withStatus(EventStatus.PROCESSED);
                        }
                        break;

                    case STOCK_ADJUSTED:
                        updatedStock = stock.adjust(event.getAvailable());
                        processedEvent = event.withStatus(EventStatus.PROCESSED);
                        break;

                    case STOCK_SYNC_SENT:
                        processedEvent = event.withStatus(EventStatus.PROCESSED);
                        break;

                    case MARKETPLACE_STOCK_RESTORED:
                        var existingCancellation = stockEventRepository.findProcessedRestorationOrCancellation(
                            event.getAccountId(),
                            event.getSku(),
                            event.getExternalOrderId(),
                            event.getMarketplace(),
                            EventType.ORDER_CANCELLED
                        );
                        if (existingCancellation.isPresent()) {
                            log.info("Order already cancelled: marking MARKETPLACE_STOCK_RESTORED as duplicate");
                            processedEvent = event.withStatusAndNotes(
                                EventStatus.DUPLICATE_LOGICAL,
                                "Order already cancelled"
                            );
                        } else {
                            updatedStock = stock.credit(event.getQuantity());
                            processedEvent = event.withStatus(EventStatus.PROCESSED);
                        }
                        break;
                }

                updatedStock = updatedStock.withLastEventId(processedEvent.getEventId());
                stockRepository.save(updatedStock);
                stockEventRepository.save(processedEvent);

                if (updatedStock.getAvailable() != balanceBefore) {
                    int delta = updatedStock.getAvailable() - balanceBefore;
                    var history = StockHistory.create(
                        event.getAccountId(),
                        event.getSku(),
                        event.getEventId(),
                        event.getType(),
                        event.getMarketplace(),
                        event.getExternalOrderId(),
                        delta,
                        balanceBefore,
                        updatedStock.getAvailable(),
                        event.getOccurredAt(),
                        describeEvent(event)
                    );
                    stockHistoryRepository.save(history);
                }

                eventPublisher.publish(processedEvent);

                if (event.getType() == EventType.STOCK_ADJUSTED) {
                    reprocessPendingOrderCancellations(event);
                }

                if (event.getType() == EventType.ORDER_CREATED) {
                    reprocessPendingOrderCancellations(event);
                }

                var response = EventResponse.builder()
                    .eventId(event.getEventId())
                    .status(processedEvent.getStatus())
                    .message(describeProcessingResult(processedEvent))
                    .processedAt(Instant.now())
                    .build();

                log.info("Event processed successfully: status={}", processedEvent.getStatus());
                return response;

            } catch (InsufficientStockException e) {
                log.warn("Insufficient stock for event: {}", e.getMessage());
                var inconsistentEvent = event.withStatusAndNotes(
                    EventStatus.INCONSISTENT,
                    e.getMessage()
                );
                stockEventRepository.save(inconsistentEvent);
                eventPublisher.publish(inconsistentEvent);

                var response = EventResponse.builder()
                    .eventId(event.getEventId())
                    .status(EventStatus.INCONSISTENT)
                    .message(e.getMessage())
                    .processedAt(Instant.now())
                    .build();

                return response;
            }

        } finally {
            MDC.clear();
        }
    }

    private void reprocessPendingOrderCancellations(StockEvent currentEvent) {
        var pending = stockEventRepository.findPendingOrderCancelled(
            currentEvent.getAccountId(),
            currentEvent.getSku(),
            currentEvent.getExternalOrderId(),
            currentEvent.getMarketplace()
        );

        if (pending.isPresent()) {
            log.info("Found pending ORDER_CANCELLED, reprocessing: eventId={}", pending.get().getEventId());
            this.process(pending.get());
        }
    }

    private Stock createNewStock(String accountId, String sku) {
        return new Stock(accountId, sku, 0, 0, Instant.now(), null);
    }

    private String describeProcessingResult(StockEvent event) {
        return switch (event.getType()) {
            case ORDER_CREATED -> event.getStatus() == EventStatus.PROCESSED
                ? "Order created, stock debited"
                : event.getStatus() == EventStatus.INCONSISTENT
                ? "Order created but insufficient stock"
                : "Order created but in " + event.getStatus() + " status";
            case ORDER_CANCELLED -> event.getStatus() == EventStatus.PROCESSED
                ? "Order cancelled, stock credited"
                : "Order cancelled with status: " + event.getStatus();
            case STOCK_ADJUSTED -> "Stock adjusted to " + event.getAvailable();
            case STOCK_SYNC_SENT -> "Stock sync sent to marketplace";
            case MARKETPLACE_STOCK_RESTORED -> "Marketplace stock restored";
        };
    }

    private String describeEvent(StockEvent event) {
        return switch (event.getType()) {
            case ORDER_CREATED -> "Order created: " + event.getExternalOrderId();
            case ORDER_CANCELLED -> "Order cancelled: " + event.getExternalOrderId();
            case STOCK_ADJUSTED -> "Stock adjustment";
            case STOCK_SYNC_SENT -> "Stock sync sent";
            case MARKETPLACE_STOCK_RESTORED -> "Marketplace restoration: " + event.getExternalOrderId();
        };
    }
}





