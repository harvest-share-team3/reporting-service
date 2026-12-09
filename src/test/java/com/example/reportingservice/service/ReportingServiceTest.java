package com.example.reportingservice.service;

import com.example.reportingservice.client.DeliveryClient;
import com.example.reportingservice.model.CompletedDonation;
import com.example.reportingservice.model.MonthlyReport;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportingServiceTest {

    private DeliveryClient deliveryClient;
    private ReportingService reportingService;

    @BeforeEach
    void setUp() {
        deliveryClient = mock(DeliveryClient.class);

        CircuitBreakerFactory<?, ?> factory =
                mock(CircuitBreakerFactory.class);

        CircuitBreaker breaker = mock(CircuitBreaker.class);

        when(factory.create("deliveryService"))
                .thenReturn(breaker);

        when(breaker.run(any(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);
            Function<Throwable, ?> fallback =
                    invocation.getArgument(1);

            try {
                return supplier.get();
            } catch (Exception error) {
                return fallback.apply(error);
            }
        });

        reportingService =
                new ReportingService(deliveryClient, factory);
    }

    @Test
    void generatesMonthlyReport() {

        List<CompletedDonation> donations = List.of(
                new CompletedDonation(
                        1L, "Bread", 20, "Bakery",
                        "Shelter A",
                        Instant.parse("2026-12-05T12:00:00Z")),
                new CompletedDonation(
                        2L, "Vegetables", 15, "Produce",
                        "Shelter B",
                        Instant.parse("2026-12-07T12:00:00Z"))
        );

        when(deliveryClient.getCompletedDonations(
                2026, 12, "test-token"))
                .thenReturn(donations);

        MonthlyReport report = reportingService.generateReport(
                "david", 2026, 12, "test-token");

        assertEquals("david", report.restaurant());
        assertEquals(2026, report.year());
        assertEquals(12, report.month());
        assertEquals(2, report.totalDonations());
        assertEquals(35L, report.totalQuantity());
        assertEquals(2, report.donations().size());
    }

    @Test
    void generatesEmptyReport() {

        when(deliveryClient.getCompletedDonations(
                2026, 12, "test-token"))
                .thenReturn(List.of());

        MonthlyReport report = reportingService.generateReport(
                "david", 2026, 12, "test-token");

        assertEquals(0, report.totalDonations());
        assertEquals(0L, report.totalQuantity());
        assertTrue(report.donations().isEmpty());
    }

    @Test
    void handlesUnavailableDeliveryService() {

        when(deliveryClient.getCompletedDonations(
                2026, 12, "test-token"))
                .thenThrow(new RuntimeException("Service unavailable"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reportingService.generateReport(
                        "david", 2026, 12, "test-token"));

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode());
    }
}
