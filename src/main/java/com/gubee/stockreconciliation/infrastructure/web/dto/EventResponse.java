package com.gubee.stockreconciliation.infrastructure.web.dto;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventResponse {
    private String eventId;
    private EventStatus status;
    private String message;
    private Instant processedAt;
}

