package com.gubee.stockreconciliation.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gubee.stockreconciliation.domain.enums.EventType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating a stock or order event")
public class EventRequest {
    @NotNull(message = "eventId is required")
    @Schema(description = "Unique event identifier for idempotency", example = "evt-001")
    private String eventId;

    @NotNull(message = "type is required")
    @Schema(description = "Event type", example = "ORDER_CREATED",
        allowableValues = {"STOCK_ADJUSTED", "ORDER_CREATED", "ORDER_CANCELLED", "MARKETPLACE_STOCK_RESTORED", "STOCK_SYNC_SENT"})
    private EventType type;

    @NotNull(message = "occurredAt is required")
    @Schema(description = "Timestamp when the event occurred", example = "2026-05-28T10:00:00Z")
    private Instant occurredAt;

    @NotNull(message = "accountId is required")
    @Schema(description = "Account/client identifier", example = "account-001")
    private String accountId;

    @NotNull(message = "sku is required")
    @Schema(description = "SKU of the product", example = "PHONE-X500")
    private String sku;

    @Schema(description = "Marketplace where the order was placed (required for order events)", example = "MERCADO_LIVRE")
    private String marketplace;

    @JsonProperty("externalOrderId")
    @Schema(description = "External order identifier from the marketplace (required for order events)", example = "ML-123456")
    private String externalOrderId;

    @Schema(description = "Quantity for order/cancel/restore events", example = "2")
    private Integer quantity;

    @Schema(description = "Absolute stock value (only for STOCK_ADJUSTED events)", example = "100")
    private Integer available;

    @Schema(description = "Quantity sent for sync (only for STOCK_SYNC_SENT events)", example = "50")
    private Integer quantitySent;

    @Schema(description = "Reason for stock adjustment (optional, only for STOCK_ADJUSTED)", example = "Initial inventory count")
    private String reason;
}
