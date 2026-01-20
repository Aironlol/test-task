package com.example.generator.service;

import com.example.generator.domain.EventStatus;
import com.example.generator.domain.GeneratedEvent;
import com.example.generator.domain.OutboxMessage;
import com.example.generator.domain.OutboxStatus;
import com.example.generator.messaging.EventCreatedMessage;
import com.example.generator.mapper.EventMapper;
import com.example.generator.repo.GeneratedEventRepository;
import com.example.generator.repo.OutboxMessageRepository;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Component
public class EventGeneratorJob {
  private static final Logger log = LoggerFactory.getLogger(EventGeneratorJob.class);

  private final GeneratedEventRepository eventRepository;
  private final OutboxMessageRepository outboxRepository;
  private final ObjectMapper objectMapper;
  private final EventMapper eventMapper;
  private final String serviceName;
  private final String createdTopic;

  public EventGeneratorJob(
      GeneratedEventRepository eventRepository,
      OutboxMessageRepository outboxRepository,
      ObjectMapper objectMapper,
      EventMapper eventMapper,
      @Value("${app.service-name}") String serviceName,
      @Value("${app.kafka.created-topic}") String createdTopic) {
    this.eventRepository = eventRepository;
    this.outboxRepository = outboxRepository;
    this.objectMapper = objectMapper;
    this.eventMapper = eventMapper;
    this.serviceName = serviceName;
    this.createdTopic = createdTopic;
  }

  @Scheduled(fixedDelayString = "${app.generation-period-ms}")
  @Transactional
  public void generate() throws Exception {
    UUID eventId = UUID.randomUUID();
    Instant now = Instant.now();
    String eventType = "DEMO";
    String payload = objectMapper.writeValueAsString(Map.of("message", "hello", "seq", now.toString()));

    GeneratedEvent event = GeneratedEvent.builder()
        .id(eventId)
        .creatorService(serviceName)
        .eventType(eventType)
        .payload(payload)
        .occurredAt(now)
        .status(EventStatus.NEW)
        .build();
    eventRepository.save(event);

    EventCreatedMessage createdMessage = eventMapper.toMessage(event);
    String messageJson = objectMapper.writeValueAsString(createdMessage);

    OutboxMessage outbox = OutboxMessage.builder()
        .id(UUID.randomUUID())
        .topic(createdTopic)
        .messageKey(eventId.toString())
        .messageType("EventCreated")
        .payload(messageJson)
        .status(OutboxStatus.NEW)
        .createdAt(now)
        .attempts(0)
        .build();
    outboxRepository.save(outbox);

    log.info("Создано событие: eventId={}, type={}, topic={}", eventId, eventType, createdTopic);
  }
}

