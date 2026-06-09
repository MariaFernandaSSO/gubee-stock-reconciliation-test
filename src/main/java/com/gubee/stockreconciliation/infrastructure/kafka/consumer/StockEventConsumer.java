package com.gubee.stockreconciliation.infrastructure.kafka.consumer;

import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.port.in.ProcessEventUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockEventConsumer {

    private final ProcessEventUseCase processEventUseCase;
    @KafkaListener(
        topics = "stock-events",
        groupId = "stock-reconciliation",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(@Payload StockEvent event, Acknowledgment ack) {
        try {
            log.info("Consumed event from Kafka: eventId={}", event.getEventId());
            
            processEventUseCase.process(event);
            
            ack.acknowledge();
            log.debug("Event acknowledged: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("Error processing event from Kafka: eventId={}, error={}", 
                event.getEventId(), e.getMessage(), e);
        }
    }
}


