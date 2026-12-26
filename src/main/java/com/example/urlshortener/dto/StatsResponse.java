package com.example.urlshortener.dto;

import java.time.Instant;

public record StatsResponse(
        String originalUrl,
        String shortCode,
        int clickCount,
        Instant createdAt
) {}