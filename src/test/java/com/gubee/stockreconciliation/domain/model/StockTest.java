package com.gubee.stockreconciliation.domain.model;

import com.gubee.stockreconciliation.domain.exception.InsufficientStockException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Stock Domain Tests")
class StockTest {

    @Test
    @DisplayName("should debit stock successfully")
    void testDebitSuccess() {
        var stock = new Stock("account-001", "ABC-123", 10, 0, Instant.now(), null);
        var result = stock.debit(3);

        assertEquals(7, result.getAvailable());
        assertEquals(1, result.getVersion());
    }

    @Test
    @DisplayName("should throw InsufficientStockException when debiting more than available")
    void testDebitInsufficientStock() {
        var stock = new Stock("account-001", "ABC-123", 5, 0, Instant.now(), null);

        assertThrows(InsufficientStockException.class, () -> stock.debit(6));
    }

    @Test
    @DisplayName("should credit stock successfully")
    void testCreditSuccess() {
        var stock = new Stock("account-001", "ABC-123", 10, 0, Instant.now(), null);
        var result = stock.credit(5);

        assertEquals(15, result.getAvailable());
        assertEquals(1, result.getVersion());
    }

    @Test
    @DisplayName("should adjust stock to new value")
    void testAdjustSuccess() {
        var stock = new Stock("account-001", "ABC-123", 10, 0, Instant.now(), null);
        var result = stock.adjust(25);

        assertEquals(25, result.getAvailable());
        assertEquals(1, result.getVersion());
    }

    @Test
    @DisplayName("should update lastEventId")
    void testWithLastEventId() {
        var stock = new Stock("account-001", "ABC-123", 10, 0, Instant.now(), null);
        var result = stock.withLastEventId("evt-001");

        assertEquals("evt-001", result.getLastEventId());
    }
}

