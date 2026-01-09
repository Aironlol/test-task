package com.example.registrar.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "reg_events",
    indexes = {
      @Index(name = "idx_reg_events_occurred_at", columnList = "occurred_at"),
      @Index(name = "idx_reg_events_type", columnList = "event_type"),
      @Index(name = "idx_reg_events_source", columnList = "source_service")
    })
public class RegisteredEvent {
  @Id
  @Column(name = "event_id", nullable = false)
  private UUID eventId;

  @Column(name = "source_service", nullable = false)
  private String sourceService;

  @Column(name = "event_type", nullable = false)
  private String eventType;

  @Column(name = "occurred_at", nullable = false)
  private Instant occurredAt;

  @Column(name = "payload", nullable = false, columnDefinition = "text")
  private String payload;

  @Column(name = "registered_at", nullable = false)
  private Instant registeredAt;

  @Column(name = "ack_enqueued", nullable = false)
  private boolean ackEnqueued;

  protected RegisteredEvent() {}

  public RegisteredEvent(
      UUID eventId,
      String sourceService,
      String eventType,
      Instant occurredAt,
      String payload,
      Instant registeredAt,
      boolean ackEnqueued) {
    this.eventId = eventId;
    this.sourceService = sourceService;
    this.eventType = eventType;
    this.occurredAt = occurredAt;
    this.payload = payload;
    this.registeredAt = registeredAt;
    this.ackEnqueued = ackEnqueued;
  }

  public UUID getEventId() {
    return eventId;
  }

  public String getSourceService() {
    return sourceService;
  }

  public String getEventType() {
    return eventType;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }

  public String getPayload() {
    return payload;
  }

  public Instant getRegisteredAt() {
    return registeredAt;
  }

  public boolean isAckEnqueued() {
    return ackEnqueued;
  }

  public void setAckEnqueued(boolean ackEnqueued) {
    this.ackEnqueued = ackEnqueued;
  }
}

