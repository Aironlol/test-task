package com.example.generator.kafka;

import com.example.generator.messaging.EventAckMessage;
import com.example.generator.domain.EventStatus;
import com.example.generator.repo.GeneratedEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AckListener {
  private static final Logger log = LoggerFactory.getLogger(AckListener.class);

  private final ObjectMapper objectMapper;
  private final GeneratedEventRepository eventRepository;
  private final String ackTopic;

  public AckListener(
      ObjectMapper objectMapper,
      GeneratedEventRepository eventRepository,
      @Value("${app.kafka.ack-topic}") String ackTopic) {
    this.objectMapper = objectMapper;
    this.eventRepository = eventRepository;
    this.ackTopic = ackTopic;
  }

  @KafkaListener(topics = "${app.kafka.ack-topic}", groupId = "${spring.application.name}")
  @Transactional
  public void onAck(String value) throws Exception {
    EventAckMessage ack = objectMapper.readValue(value, EventAckMessage.class);
    UUID eventId = ack.eventId();

    eventRepository
        .findById(eventId)
        .ifPresent(
            event -> {
              if (event.getStatus() == EventStatus.ACKED) {
                return;
              }
              event.markAcked(Instant.now());
              eventRepository.save(event);
            });

    log.info("Получено подтверждение: eventId={}, topic={}", eventId, ackTopic);
  }
}
