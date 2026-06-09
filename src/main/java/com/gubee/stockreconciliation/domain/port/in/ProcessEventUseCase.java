package com.gubee.stockreconciliation.domain.port.in;

import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.infrastructure.web.dto.EventResponse;

public interface ProcessEventUseCase {
    EventResponse process(StockEvent event);
}

