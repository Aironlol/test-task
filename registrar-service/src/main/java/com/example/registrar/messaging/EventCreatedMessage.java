package com.example.registrar.messaging;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record EventCreatedMessage(
    UUID eventId, String sourceService, String eventType, Instant occurredAt, String payload) {}

