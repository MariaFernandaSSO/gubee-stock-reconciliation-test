package com.gubee.stockreconciliation.domain.model;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class StockEvent {
    private String eventId;
    private EventType type;
    private EventStatus status;
    private String accountId;
    private String sku;
    private String marketplace;
    private String externalOrderId;
    private Integer quantity;
    private Integer available;
    private Integer quantitySent;
    private String reason;
    private Instant occurredAt;
    private Instant processedAt;
    private String notes;


    public boolean isOrderEvent() {
        return type == EventType.ORDER_CREATED || type == EventType.ORDER_CANCELLED;
    }

    public boolean isAdjustment() {
        return type == EventType.STOCK_ADJUSTED;
    }

    public boolean isSyncSent() {
        return type == EventType.STOCK_SYNC_SENT;
    }

    public boolean isMarketplaceRestored() {
        return type == EventType.MARKETPLACE_STOCK_RESTORED;
    }

    public StockEvent withStatus(EventStatus newStatus) {
        return new StockEvent(
            this.eventId,
            this.type,
            newStatus,
            this.accountId,
            this.sku,
            this.marketplace,
            this.externalOrderId,
            this.quantity,
            this.available,
            this.quantitySent,
            this.reason,
            this.occurredAt,
            this.processedAt,
            this.notes
        );
    }

    public StockEvent withStatusAndNotes(EventStatus newStatus, String notes) {
        return new StockEvent(
            this.eventId,
            this.type,
            newStatus,
            this.accountId,
            this.sku,
            this.marketplace,
            this.externalOrderId,
            this.quantity,
            this.available,
            this.quantitySent,
            this.reason,
            this.occurredAt,
            this.processedAt,
            notes
        );
    }
}



