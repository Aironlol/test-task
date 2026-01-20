package com.example.registrar.messaging;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record EventAckMessage(UUID eventId, String sourceService, Instant registeredAt, String status) {}

