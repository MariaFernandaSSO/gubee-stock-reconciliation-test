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
public class InconsistencyResponse {
    private String eventId;
    private String type;
    private String status;
    private String accountId;
    private String sku;
    private String marketplace;
    private String externalOrderId;
    private Instant occurredAt;
    private String notes;
}

