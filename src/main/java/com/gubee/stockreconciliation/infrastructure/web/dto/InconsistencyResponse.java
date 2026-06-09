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
@Schema(description = "An event that is pending or inconsistent")
public class InconsistencyResponse {
    @Schema(description = "Event identifier", example = "evt-cancel-123")
    private String eventId;

    @Schema(description = "Event type", example = "ORDER_CANCELLED")
    private String type;

    @Schema(description = "Current event status", example = "PENDING")
    private String status;

    @Schema(description = "Account/client identifier", example = "account-001")
    private String accountId;

    @Schema(description = "SKU of the product", example = "ABC-123")
    private String sku;

    @Schema(description = "Marketplace where the event originated", example = "MERCADO_LIVRE")
    private String marketplace;

    @Schema(description = "External order identifier", example = "ML-999")
    private String externalOrderId;

    @Schema(description = "Timestamp when the event occurred", example = "2026-05-28T10:05:00Z")
    private Instant occurredAt;

    @Schema(description = "Additional notes about the inconsistency or pending reason",
        example = "Order cancelled without corresponding order created")
    private String notes;
}
