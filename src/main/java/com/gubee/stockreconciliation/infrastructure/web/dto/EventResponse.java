package com.gubee.stockreconciliation.infrastructure.web.dto;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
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
@Schema(description = "Response returned after processing an event")
public class EventResponse {
    @Schema(description = "Same eventId sent in the request", example = "evt-001")
    private String eventId;

    @Schema(description = "Processing result status", example = "PROCESSED")
    private EventStatus status;

    @Schema(description = "Human-readable message about the processing result", example = "Order created, stock debited")
    private String message;

    @Schema(description = "Timestamp when the event was processed", example = "2026-05-28T10:00:01Z")
    private Instant processedAt;
}
