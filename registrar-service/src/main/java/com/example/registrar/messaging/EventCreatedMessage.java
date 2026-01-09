package com.example.registrar.messaging;

import java.time.Instant;
import java.util.UUID;

public record EventCreatedMessage(
    UUID eventId, String sourceService, String eventType, Instant occurredAt, String payload) {}

