package com.gotham.ingest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private static final String TOPIC = "eventos";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publicar(Evento evento) {
        String mensaje = String.format(
            "{\"id\":%d,\"tipo\":\"%s\",\"payload\":\"%s\"}",
            evento.getId(), evento.getTipo(), evento.getPayload()
        );
        log.info("Publicando evento en Kafka: {}", mensaje);
        kafkaTemplate.send(TOPIC, String.valueOf(evento.getId()), mensaje);
    }
}