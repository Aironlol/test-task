package com.example.generator.api.dto;

public record StatsResponse(long generatedTotal, long ackedTotal, long pendingTotal) {}

