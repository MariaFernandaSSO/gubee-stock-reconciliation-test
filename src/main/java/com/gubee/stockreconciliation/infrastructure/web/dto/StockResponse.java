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
@Schema(description = "Current stock balance for a SKU and account")
public class StockResponse {
    @Schema(description = "Account/client identifier", example = "account-001")
    private String accountId;

    @Schema(description = "SKU of the product", example = "PHONE-X500")
    private String sku;

    @Schema(description = "Current available stock quantity", example = "95")
    private int available;

    @Schema(description = "Timestamp of the last stock update", example = "2026-05-28T10:05:01Z")
    private Instant lastUpdatedAt;

    @Schema(description = "ID of the last event that modified this stock", example = "evt-002")
    private String lastEventId;
}
