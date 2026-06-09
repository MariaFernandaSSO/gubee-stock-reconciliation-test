package com.gubee.stockreconciliation.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockResponse {
    private String accountId;
    private String sku;
    private int available;
    private Instant lastUpdatedAt;
    private String lastEventId;
}

