package com.gubee.stockreconciliation.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "A single entry in the stock change history")
public class StockHistoryResponse {
    @Schema(description = "Event identifier", example = "evt-001")
    private String eventId;

    @Schema(description = "Type of event that caused the change", example = "ORDER_CREATED")
    private String eventType;

    @Schema(description = "Marketplace where the event originated", example = "MERCADO_LIVRE")
    private String marketplace;

    @Schema(description = "External order identifier", example = "ML-123456")
    private String externalOrderId;

    @Schema(description = "Change in stock quantity (positive for credit, negative for debit)", example = "-2")
    private int delta;

    @Schema(description = "Stock balance before this event", example = "100")
    private int balanceBefore;

    @Schema(description = "Stock balance after this event", example = "98")
    private int balanceAfter;

    @Schema(description = "Timestamp when the event occurred", example = "2026-05-28T10:00:00Z")
    private Instant occurredAt;

    @Schema(description = "Human-readable description of the change", example = "Order created: ML-123456")
    private String description;
}
