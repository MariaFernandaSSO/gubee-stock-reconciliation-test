package com.gubee.stockreconciliation.infrastructure.web.mapper;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.infrastructure.web.dto.EventRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EventRequestMapper {
    public StockEvent toDomain(EventRequest request) {
        return new StockEvent(
            request.getEventId(),
            request.getType(),
            EventStatus.PROCESSED,  // Status inicial, pode mudar durante processamento
            request.getAccountId(),
            request.getSku(),
            request.getMarketplace(),
            request.getExternalOrderId(),
            request.getQuantity(),
            request.getAvailable(),
            request.getQuantitySent(),
            request.getReason(),
            request.getOccurredAt(),
            Instant.now(),
            null
        );
    }
}

