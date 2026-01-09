package com.example.generator.messaging;

import java.time.Instant;
import java.util.UUID;

public record EventAckMessage(UUID eventId, String sourceService, Instant registeredAt, String status) {}

