package com.example.registrar.service;

import com.example.registrar.domain.OutboxMessage;
import com.example.registrar.domain.OutboxStatus;
import com.example.registrar.domain.RegisteredEvent;
import com.example.registrar.messaging.EventAckMessage;
import com.example.registrar.messaging.EventCreatedMessage;
import com.example.registrar.repo.OutboxMessageRepository;
import com.example.registrar.repo.RegisteredEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventCreatedListener {
  private static final Logger log = LoggerFactory.getLogger(EventCreatedListener.class);

  private final ObjectMapper objectMapper;
  private final RegisteredEventRepository eventRepository;
  private final OutboxMessageRepository outboxRepository;
  private final String createdTopic;
  private final String ackTopicPrefix;

  public EventCreatedListener(
      ObjectMapper objectMapper,
      RegisteredEventRepository eventRepository,
      OutboxMessageRepository outboxRepository,
      @Value("${app.kafka.created-topic}") String createdTopic,
      @Value("${app.kafka.ack-topic-prefix}") String ackTopicPrefix) {
    this.objectMapper = objectMapper;
    this.eventRepository = eventRepository;
    this.outboxRepository = outboxRepository;
    this.createdTopic = createdTopic;
    this.ackTopicPrefix = ackTopicPrefix;
  }

  @KafkaListener(topics = "${app.kafka.created-topic}", groupId = "${spring.application.name}")
  @Transactional
  public void onCreated(String value) throws Exception {
    EventCreatedMessage created = objectMapper.readValue(value, EventCreatedMessage.class);
    UUID eventId = created.eventId();
    String sourceService = created.sourceService();
    Instant now = Instant.now();

    RegisteredEvent existing = eventRepository.findById(eventId).orElse(null);
    if (existing == null) {
      RegisteredEvent saved =
          new RegisteredEvent(
              eventId,
              sourceService,
              created.eventType(),
              created.occurredAt(),
              created.payload(),
              now,
              false);
      eventRepository.save(saved);
      existing = saved;
      log.info("Зарегистрировано событие: eventId={}, source={}, topic={}", eventId, sourceService, createdTopic);
    } else {
      log.info("Дубликат события: eventId={}, source={}, topic={}", eventId, sourceService, createdTopic);
    }

    if (!existing.isAckEnqueued()) {
      String ackTopic = ackTopicPrefix + sourceService;
      EventAckMessage ack = new EventAckMessage(eventId, sourceService, now, "REGISTERED");
      String ackJson = objectMapper.writeValueAsString(ack);

      OutboxMessage outbox =
          new OutboxMessage(
              UUID.randomUUID(),
              ackTopic,
              eventId.toString(),
              "EventAck",
              ackJson,
              OutboxStatus.NEW,
              now,
              null,
              0);
      outboxRepository.save(outbox);
      existing.setAckEnqueued(true);
      eventRepository.save(existing);

      log.info("Подтверждение поставлено в outbox: eventId={}, ackTopic={}", eventId, ackTopic);
    }
  }
}

