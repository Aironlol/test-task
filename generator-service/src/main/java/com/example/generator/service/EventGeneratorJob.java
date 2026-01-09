package com.example.generator.service;

import com.example.generator.domain.EventStatus;
import com.example.generator.domain.GeneratedEvent;
import com.example.generator.domain.OutboxMessage;
import com.example.generator.domain.OutboxStatus;
import com.example.generator.messaging.EventCreatedMessage;
import com.example.generator.repo.GeneratedEventRepository;
import com.example.generator.repo.OutboxMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventGeneratorJob {
  private static final Logger log = LoggerFactory.getLogger(EventGeneratorJob.class);

  private final GeneratedEventRepository eventRepository;
  private final OutboxMessageRepository outboxRepository;
  private final ObjectMapper objectMapper;
  private final String serviceName;
  private final String createdTopic;

  public EventGeneratorJob(
      GeneratedEventRepository eventRepository,
      OutboxMessageRepository outboxRepository,
      ObjectMapper objectMapper,
      @Value("${app.service-name}") String serviceName,
      @Value("${app.kafka.created-topic}") String createdTopic) {
    this.eventRepository = eventRepository;
    this.outboxRepository = outboxRepository;
    this.objectMapper = objectMapper;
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

    GeneratedEvent event =
        new GeneratedEvent(eventId, serviceName, eventType, payload, now, EventStatus.NEW, null);
    eventRepository.save(event);

    EventCreatedMessage createdMessage =
        new EventCreatedMessage(eventId, serviceName, eventType, now, payload);
    String messageJson = objectMapper.writeValueAsString(createdMessage);

    OutboxMessage outbox =
        new OutboxMessage(
            UUID.randomUUID(),
            createdTopic,
            eventId.toString(),
            "EventCreated",
            messageJson,
            OutboxStatus.NEW,
            now,
            null,
            0);
    outboxRepository.save(outbox);

    log.info("Создано событие: eventId={}, type={}, topic={}", eventId, eventType, createdTopic);
  }
}

