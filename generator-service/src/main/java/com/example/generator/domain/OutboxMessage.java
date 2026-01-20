package com.example.generator.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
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
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
        name = "gen_outbox",
        indexes = {@Index(name = "idx_gen_outbox_status_created", columnList = "status, created_at")})
public class OutboxMessage {
  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

  @Column(name = "topic", nullable = false)
  private String topic;

  @Column(name = "message_key", nullable = false)
  private String messageKey;

  @Column(name = "message_type", nullable = false)
  private String messageType;

  @Column(name = "payload", nullable = false, columnDefinition = "text")
  private String payload;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private OutboxStatus status;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "published_at")
  private Instant publishedAt;

  @Column(name = "attempts", nullable = false)
  private int attempts;

  @Version
  @Column(name = "version", nullable = false)
  private long version;

  public void markPublished(Instant publishedAt) {
    this.status = OutboxStatus.PUBLISHED;
    this.publishedAt = publishedAt;
  }

  public void incrementAttempts() {
    this.attempts++;
  }
}

