package com.gubee.stockreconciliation.infrastructure.web.controller;

import com.gubee.stockreconciliation.application.service.StockQueryService;
import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.infrastructure.web.dto.InconsistencyResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Inconsistencies", description = "Endpoints for querying events with problems (pending, inconsistent, or by status)")
public class InconsistencyController {

    private final StockQueryService stockQueryService;

    @GetMapping("/events")
    @Operation(summary = "Get events by status", description = "Returns all events filtered by status. If no status is provided, returns all events.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Events retrieved",
            content = @Content(schema = @Schema(implementation = InconsistencyResponse.class)))
    })
    public ResponseEntity<List<InconsistencyResponse>> getEventsByStatus(
        @Parameter(description = "Filter by event status (PROCESSED, PENDING, INCONSISTENT, DUPLICATE_LOGICAL, IGNORED)", example = "PENDING")
        @RequestParam(required = false) EventStatus status
    ) {
        log.info("Querying events by status: status={}", status);

        List<InconsistencyResponse> events;
        if (status != null) {
            events = stockQueryService.getEventsByStatus(status);
        } else {
            events = stockQueryService.getAllEvents();
        }

        return ResponseEntity.ok(events);
    }

    @GetMapping("/events/inconsistencies")
    @Operation(summary = "Get pending and inconsistent events", 
        description = "Returns all events with status PENDING or INCONSISTENT that require manual review")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inconsistencies retrieved",
            content = @Content(schema = @Schema(implementation = InconsistencyResponse.class)))
    })
    public ResponseEntity<List<InconsistencyResponse>> getEventInconsistencies() {
        log.info("Querying all inconsistencies and pending events");

        var inconsistencies = stockQueryService.getInconsistencies();

        return ResponseEntity.ok(inconsistencies);
    }

    @GetMapping("/inconsistencies")
    @Operation(summary = "Get pending and inconsistent events (alias)", 
        description = "Alias for /events/inconsistencies. Returns all events with status PENDING or INCONSISTENT.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inconsistencies retrieved",
            content = @Content(schema = @Schema(implementation = InconsistencyResponse.class)))
    })
    public ResponseEntity<List<InconsistencyResponse>> getInconsistencies() {
        log.info("Querying all inconsistencies and pending events");

        var inconsistencies = stockQueryService.getInconsistencies();

        return ResponseEntity.ok(inconsistencies);
    }
}
