package com.gubee.stockreconciliation.infrastructure.kafka.producer;

import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.port.out.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventPublisher implements EventPublisher {

    private static final String TOPIC = "stock-events";

    private final KafkaTemplate<String, StockEvent> kafkaTemplate;

    @Override
    public void publish(StockEvent event) {
        String key = event.getAccountId() + ":" + event.getSku();
        
        log.info("Publishing event to Kafka: topic={}, key={}, eventId={}, status={}", 
            TOPIC, key, event.getEventId(), event.getStatus());
        
        kafkaTemplate.send(TOPIC, key, event);
    }
}

