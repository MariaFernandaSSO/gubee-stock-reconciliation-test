package com.gubee.stockreconciliation.infrastructure.web.controller;

import com.gubee.stockreconciliation.domain.port.in.ProcessEventUseCase;
import com.gubee.stockreconciliation.infrastructure.web.dto.EventRequest;
import com.gubee.stockreconciliation.infrastructure.web.dto.EventResponse;
import com.gubee.stockreconciliation.infrastructure.web.mapper.EventRequestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
@Validated
@Tag(name = "Events", description = "Endpoints for receiving and processing stock and order events")
public class EventController {

    private final ProcessEventUseCase processEventUseCase;
    private final EventRequestMapper eventRequestMapper;

    @PostMapping
    @Operation(summary = "Receive a stock or order event", description = "Processes a single event (STOCK_ADJUSTED, ORDER_CREATED, ORDER_CANCELLED, MARKETPLACE_STOCK_RESTORED, STOCK_SYNC_SENT) and returns the processing status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Event processed successfully",
            content = @Content(schema = @Schema(implementation = EventResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request body or validation error"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<EventResponse> receiveEvent(@Valid @RequestBody EventRequest request) {
        log.info("Received event: type={}, eventId={}", request.getType(), request.getEventId());

        var domainEvent = eventRequestMapper.toDomain(request);
        var response = processEventUseCase.process(domainEvent);

        return ResponseEntity.ok(response);
    }
}
