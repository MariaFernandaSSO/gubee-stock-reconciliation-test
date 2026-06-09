package com.gubee.stockreconciliation.application.service;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.enums.EventType;
import com.gubee.stockreconciliation.domain.model.Stock;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.port.out.EventPublisher;
import com.gubee.stockreconciliation.domain.port.out.StockEventRepository;
import com.gubee.stockreconciliation.domain.port.out.StockHistoryRepository;
import com.gubee.stockreconciliation.domain.port.out.StockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProcessEventService Unit Tests")
class ProcessEventServiceTest {

    @Mock
    private StockRepository stockRepository;
    @Mock
    private StockEventRepository stockEventRepository;
    @Mock
    private StockHistoryRepository stockHistoryRepository;
    @Mock
    private EventPublisher eventPublisher;

    private ProcessEventService service;

    @BeforeEach
    void setUp() {
        service = new ProcessEventService(
            stockRepository, stockEventRepository, stockHistoryRepository, eventPublisher
        );
    }

    @Test
    @DisplayName("should return IGNORED when eventId already exists")
    void testProcessReturnsIgnoredForDuplicateEventId() {
        var event = createOrderEvent("evt-001", "account-001", "ABC-123", "ML", "ML-001", 2);
        var existing = event.withStatus(EventStatus.PROCESSED);

        when(stockEventRepository.findByEventId("evt-001")).thenReturn(Optional.of(existing));

        var response = service.process(event);

        assertEquals(EventStatus.IGNORED, response.getStatus());
        verify(stockEventRepository, never()).save(any());
    }

    @Test
    @DisplayName("should return DUPLICATE_LOGICAL when same business operation exists")
    void testProcessReturnsDuplicateLogical() {
        var event = createOrderEvent("evt-002", "account-001", "ABC-123", "ML", "ML-001", 2);

        when(stockEventRepository.findByEventId("evt-002")).thenReturn(Optional.empty());
        when(stockEventRepository.findDuplicate("account-001", "ABC-123", "ML-001", "ML", EventType.ORDER_CREATED))
            .thenReturn(Optional.of(event.withStatus(EventStatus.PROCESSED)));

        var response = service.process(event);

        assertEquals(EventStatus.DUPLICATE_LOGICAL, response.getStatus());
    }

    @Test
    @DisplayName("should return INCONSISTENT when stock is insufficient")
    void testProcessReturnsInconsistentForInsufficientStock() {
        var event = createOrderEvent("evt-003", "account-001", "ABC-123", "ML", "ML-002", 10);
        var stock = new Stock("account-001", "ABC-123", 3, 0, Instant.now(), null);

        when(stockEventRepository.findByEventId("evt-003")).thenReturn(Optional.empty());
        when(stockEventRepository.findDuplicate(any(), any(), any(), any(), any())).thenReturn(Optional.empty());
        when(stockRepository.findByAccountIdAndSkuForUpdate("account-001", "ABC-123"))
            .thenReturn(Optional.of(stock));

        var response = service.process(event);

        assertEquals(EventStatus.INCONSISTENT, response.getStatus());
        verify(stockEventRepository).save(argThat(e -> e.getStatus() == EventStatus.INCONSISTENT));
    }

    @Test
    @DisplayName("should return PENDING when ORDER_CANCELLED without ORDER_CREATED")
    void testProcessReturnsPendingForOrphanCancellation() {
        var event = createCancelEvent("evt-004", "account-001", "ABC-123", "ML", "ML-003", 2);

        when(stockEventRepository.findByEventId("evt-004")).thenReturn(Optional.empty());
        when(stockEventRepository.findDuplicate(any(), any(), any(), any(), any())).thenReturn(Optional.empty());
        when(stockEventRepository.findProcessedOrderCreated("account-001", "ABC-123", "ML-003", "ML"))
            .thenReturn(Optional.empty());

        var response = service.process(event);

        assertEquals(EventStatus.PENDING, response.getStatus());
    }

    @Test
    @DisplayName("should process ORDER_CREATED successfully")
    void testProcessOrderCreated() {
        var event = createOrderEvent("evt-005", "account-001", "ABC-123", "ML", "ML-004", 2);
        var stock = new Stock("account-001", "ABC-123", 10, 0, Instant.now(), null);

        when(stockEventRepository.findByEventId("evt-005")).thenReturn(Optional.empty());
        when(stockRepository.findByAccountIdAndSkuForUpdate("account-001", "ABC-123"))
            .thenReturn(Optional.of(stock));
        when(stockRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.process(event);

        assertEquals(EventStatus.PROCESSED, response.getStatus());
        verify(stockRepository).save(argThat(s -> s.getAvailable() == 8));
    }

    @Test
    @DisplayName("should process STOCK_ADJUSTED successfully")
    void testProcessStockAdjusted() {
        var event = createAdjustEvent("evt-006", "account-001", "ABC-123", 15);

        when(stockEventRepository.findByEventId("evt-006")).thenReturn(Optional.empty());
        when(stockRepository.findByAccountIdAndSkuForUpdate("account-001", "ABC-123"))
            .thenReturn(Optional.empty());
        when(stockRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.process(event);

        assertEquals(EventStatus.PROCESSED, response.getStatus());
        verify(stockRepository).save(argThat(s -> s.getAvailable() == 15));
    }

    private StockEvent createOrderEvent(String eventId, String accountId, String sku,
                                         String marketplace, String externalOrderId, int quantity) {
        return new StockEvent(
            eventId, EventType.ORDER_CREATED, EventStatus.PROCESSED,
            accountId, sku, marketplace, externalOrderId,
            quantity, null, null, null,
            Instant.now(), Instant.now(), null
        );
    }

    private StockEvent createCancelEvent(String eventId, String accountId, String sku,
                                          String marketplace, String externalOrderId, int quantity) {
        return new StockEvent(
            eventId, EventType.ORDER_CANCELLED, EventStatus.PROCESSED,
            accountId, sku, marketplace, externalOrderId,
            quantity, null, null, null,
            Instant.now(), Instant.now(), null
        );
    }

    private StockEvent createAdjustEvent(String eventId, String accountId, String sku, int available) {
        return new StockEvent(
            eventId, EventType.STOCK_ADJUSTED, EventStatus.PROCESSED,
            accountId, sku, null, null,
            null, available, null, null,
            Instant.now(), Instant.now(), null
        );
    }
}
