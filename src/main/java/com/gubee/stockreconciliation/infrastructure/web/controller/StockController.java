package com.gubee.stockreconciliation.infrastructure.web.controller;

import com.gubee.stockreconciliation.application.service.StockQueryService;
import com.gubee.stockreconciliation.infrastructure.web.dto.StockHistoryResponse;
import com.gubee.stockreconciliation.infrastructure.web.dto.StockResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
@Tag(name = "Stocks", description = "Stock query endpoints")
public class StockController {

    private final StockQueryService stockQueryService;

    @GetMapping("/{accountId}/{sku}")
    @Operation(summary = "Get current stock", description = "Returns the current stock balance for a SKU and account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock found",
            content = @Content(schema = @Schema(implementation = StockResponse.class))),
        @ApiResponse(responseCode = "404", description = "Stock not found")
    })
    public ResponseEntity<StockResponse> getCurrentStock(
        @PathVariable String accountId,
        @PathVariable String sku
    ) {
        log.info("Querying current stock: accountId={}, sku={}", accountId, sku);
        
        var response = stockQueryService.getCurrentStock(accountId, sku);
        
        if (response == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(null);
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{accountId}/{sku}/history")
    @Operation(summary = "Get stock history", description = "Returns the change history for a SKU")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "History retrieved",
            content = @Content(schema = @Schema(implementation = StockHistoryResponse.class)))
    })
    public ResponseEntity<List<StockHistoryResponse>> getHistory(
        @PathVariable String accountId,
        @PathVariable String sku
    ) {
        log.info("Querying stock history: accountId={}, sku={}", accountId, sku);
        
        var history = stockQueryService.getHistory(accountId, sku);
        
        return ResponseEntity.ok(history);
    }
}

