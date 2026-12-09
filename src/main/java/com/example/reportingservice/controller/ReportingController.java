package com.example.reportingservice.controller;

import com.example.reportingservice.model.MonthlyReport;
import com.example.reportingservice.service.ReportingService;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/monthly")
    public MonthlyReport getMonthlyReport(
            @RequestParam @Min(2000) @Max(9999) int year,
            @RequestParam @Min(1) @Max(12) int month,
            @AuthenticationPrincipal Jwt jwt) {

        String restaurant = jwt.getClaimAsString("preferred_username");

        return reportingService.generateReport(
                restaurant,
                year,
                month,
                jwt.getTokenValue()
        );
    }
}
