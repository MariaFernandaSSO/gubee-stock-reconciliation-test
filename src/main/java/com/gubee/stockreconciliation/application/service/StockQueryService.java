package com.gubee.stockreconciliation.application.service;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.port.out.StockEventRepository;
import com.gubee.stockreconciliation.domain.port.out.StockHistoryRepository;
import com.gubee.stockreconciliation.domain.port.out.StockRepository;
import com.gubee.stockreconciliation.infrastructure.web.dto.InconsistencyResponse;
import com.gubee.stockreconciliation.infrastructure.web.dto.StockHistoryResponse;
import com.gubee.stockreconciliation.infrastructure.web.dto.StockResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockQueryService {

    private final StockRepository stockRepository;
    private final StockEventRepository stockEventRepository;
    private final StockHistoryRepository stockHistoryRepository;

    public StockResponse getCurrentStock(String accountId, String sku) {
        var stock = stockRepository.findByAccountIdAndSku(accountId, sku);
        return stock
            .map(s -> StockResponse.builder()
                .accountId(s.getAccountId())
                .sku(s.getSku())
                .available(s.getAvailable())
                .lastUpdatedAt(s.getLastUpdatedAt())
                .lastEventId(s.getLastEventId())
                .build())
            .orElse(null);
    }

    public List<StockHistoryResponse> getHistory(String accountId, String sku) {
        return stockHistoryRepository.findByAccountIdAndSkuOrderByOccurredAtDesc(accountId, sku)
            .stream()
            .map(h -> StockHistoryResponse.builder()
                .eventId(h.getEventId())
                .eventType(h.getEventType().name())
                .marketplace(h.getMarketplace())
                .externalOrderId(h.getExternalOrderId())
                .delta(h.getDelta())
                .balanceBefore(h.getBalanceBefore())
                .balanceAfter(h.getBalanceAfter())
                .occurredAt(h.getOccurredAt())
                .description(h.getDescription())
                .build())
            .toList();
    }

    public List<InconsistencyResponse> getAllEvents() {
        return stockEventRepository.findAll()
            .stream()
            .map(this::toInconsistencyResponse)
            .toList();
    }

    public List<InconsistencyResponse> getEventsByStatus(EventStatus status) {
        return stockEventRepository.findByStatus(status)
            .stream()
            .map(this::toInconsistencyResponse)
            .toList();
    }

    public List<InconsistencyResponse> getInconsistencies() {
        var inconsistent = stockEventRepository.findByStatus(EventStatus.INCONSISTENT);
        var pending = stockEventRepository.findByStatus(EventStatus.PENDING);
        
        var all = new java.util.ArrayList<>(inconsistent);
        all.addAll(pending);
        
        return all.stream()
            .map(this::toInconsistencyResponse)
            .toList();
    }

    private InconsistencyResponse toInconsistencyResponse(StockEvent event) {
        return InconsistencyResponse.builder()
            .eventId(event.getEventId())
            .type(event.getType().name())
            .status(event.getStatus().name())
            .accountId(event.getAccountId())
            .sku(event.getSku())
            .marketplace(event.getMarketplace())
            .externalOrderId(event.getExternalOrderId())
            .occurredAt(event.getOccurredAt())
            .notes(event.getNotes())
            .build();
    }
}


