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
public class StockHistoryResponse {
    private String eventId;
    private String eventType;
    private String marketplace;
    private String externalOrderId;
    private int delta;
    private int balanceBefore;
    private int balanceAfter;
    private Instant occurredAt;
    private String description;
}

