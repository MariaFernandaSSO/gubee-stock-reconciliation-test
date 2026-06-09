package com.gubee.stockreconciliation.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gubee.stockreconciliation.domain.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventRequest {
    @NotNull(message = "eventId is required")
    private String eventId;

    @NotNull(message = "type is required")
    private EventType type;

    @NotNull(message = "occurredAt is required")
    private Instant occurredAt;

    @NotNull(message = "accountId is required")
    private String accountId;

    @NotNull(message = "sku is required")
    private String sku;

    private String marketplace;

    @JsonProperty("externalOrderId")
    private String externalOrderId;

    private Integer quantity;

    private Integer available;

    private Integer quantitySent;

    private String reason;
}

