package com.example.reportingservice.model;

import java.util.List;

public record MonthlyReport(
    String restaurant,
    int year,
    int month,
    int totalDonations,
    long totalQuantity,
    List<CompletedDonation> donations
) {}
