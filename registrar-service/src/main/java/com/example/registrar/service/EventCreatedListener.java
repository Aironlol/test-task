package com.example.registrar.service;

import com.example.registrar.domain.OutboxMessage;
import com.example.registrar.domain.OutboxStatus;
import com.example.registrar.domain.RegisteredEvent;
import com.example.registrar.mapper.EventMapper;
import com.example.registrar.messaging.EventAckMessage;
import com.example.registrar.messaging.EventCreatedMessage;
import com.example.registrar.repo.OutboxMessageRepository;
import com.example.registrar.repo.RegisteredEventRepository;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Component
public class EventCreatedListener {
  private static final Logger log = LoggerFactory.getLogger(EventCreatedListener.class);

  private final ObjectMapper objectMapper;
  private final RegisteredEventRepository eventRepository;
  private final OutboxMessageRepository outboxRepository;
  private final EventMapper eventMapper;
  private final String createdTopic;
  private final String ackTopicPrefix;

  public EventCreatedListener(
      ObjectMapper objectMapper,
      RegisteredEventRepository eventRepository,
      OutboxMessageRepository outboxRepository,
      EventMapper eventMapper,
      @Value("${app.kafka.created-topic}") String createdTopic,
      @Value("${app.kafka.ack-topic-prefix}") String ackTopicPrefix) {
    this.objectMapper = objectMapper;
    this.eventRepository = eventRepository;
    this.outboxRepository = outboxRepository;
    this.eventMapper = eventMapper;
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
      RegisteredEvent saved = eventMapper.toEntity(created);
      eventRepository.save(saved);
      existing = saved;
      log.info("Зарегистрировано событие: eventId={}, source={}, topic={}", eventId, sourceService, createdTopic);
    } else {
      log.info("Дубликат события: eventId={}, source={}, topic={}", eventId, sourceService, createdTopic);
    }

    if (!existing.isAckEnqueued()) {
      String ackTopic = ackTopicPrefix + sourceService;
      EventAckMessage ack = EventAckMessage.builder()
          .eventId(eventId)
          .sourceService(sourceService)
          .registeredAt(now)
          .status("REGISTERED")
          .build();
      String ackJson = objectMapper.writeValueAsString(ack);

      OutboxMessage outbox = OutboxMessage.builder()
          .id(UUID.randomUUID())
          .topic(ackTopic)
          .messageKey(eventId.toString())
          .messageType("EventAck")
          .payload(ackJson)
          .status(OutboxStatus.NEW)
          .createdAt(now)
          .attempts(0)
          .build();
      outboxRepository.save(outbox);
      existing.setAckEnqueued(true);
      eventRepository.save(existing);

      log.info("Подтверждение поставлено в outbox: eventId={}, ackTopic={}", eventId, ackTopic);
    }
  }
}

