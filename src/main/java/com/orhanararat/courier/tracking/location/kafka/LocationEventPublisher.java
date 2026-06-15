package com.orhanararat.courier.tracking.location.kafka;

import com.orhanararat.courier.tracking.location.model.event.LocationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LocationEventPublisher {

    private final KafkaTemplate<String, LocationEvent> kafkaTemplate;

    @Value("${kafka.topics.location-events}")
    private String locationEventsTopic;

    public void publish(LocationEvent event) {
        kafkaTemplate.send(locationEventsTopic, String.valueOf(event.getCourierId()), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.debug("Location event published for courier={} offset={}",
                                event.getCourierId(),
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("Failed to publish location event for courier={}",
                                event.getCourierId(), ex);
                    }
                });
    }
}
