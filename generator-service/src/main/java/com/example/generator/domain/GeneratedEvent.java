package com.example.generator.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "gen_events")
public class GeneratedEvent {
  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

  @Column(name = "creator_service", nullable = false)
  private String creatorService;

  @Column(name = "event_type", nullable = false)
  private String eventType;

  @Column(name = "payload", nullable = false, columnDefinition = "text")
  private String payload;

  @Column(name = "occurred_at", nullable = false)
  private Instant occurredAt;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private EventStatus status;

  @Column(name = "acked_at")
  private Instant ackedAt;

  protected GeneratedEvent() {}

  public GeneratedEvent(
      UUID id,
      String creatorService,
      String eventType,
      String payload,
      Instant occurredAt,
      EventStatus status,
      Instant ackedAt) {
    this.id = id;
    this.creatorService = creatorService;
    this.eventType = eventType;
    this.payload = payload;
    this.occurredAt = occurredAt;
    this.status = status;
    this.ackedAt = ackedAt;
  }

  public UUID getId() {
    return id;
  }

  public String getCreatorService() {
    return creatorService;
  }

  public String getEventType() {
    return eventType;
  }

  public String getPayload() {
    return payload;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }

  public EventStatus getStatus() {
    return status;
  }

  public Instant getAckedAt() {
    return ackedAt;
  }

  public void markAcked(Instant ackedAt) {
    this.status = EventStatus.ACKED;
    this.ackedAt = ackedAt;
  }
}

