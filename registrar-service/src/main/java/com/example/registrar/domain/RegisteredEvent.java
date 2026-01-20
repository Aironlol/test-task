package com.example.registrar.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
}

