package com.example.messaging;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EventCreatedMessage(
    UUID eventId, String sourceService, String eventType, Instant occurredAt, String payload) {}
