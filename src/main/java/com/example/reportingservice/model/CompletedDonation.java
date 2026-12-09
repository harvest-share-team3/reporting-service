package com.example.reportingservice.model;

import java.time.Instant;

public record CompletedDonation(
    Long donationId,
    String title,
    int quantity,
    String category,
    String shelter,
    Instant completedAt
) {}
