package com.example.reportingservice.service;

import com.example.reportingservice.client.DeliveryClient;
import com.example.reportingservice.model.CompletedDonation;
import com.example.reportingservice.model.MonthlyReport;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReportingService {

    private final DeliveryClient deliveryClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public ReportingService(
            DeliveryClient deliveryClient,
            CircuitBreakerFactory<?, ?> circuitBreakerFactory) {

        this.deliveryClient = deliveryClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    public MonthlyReport generateReport(
            String restaurant, int year, int month, String token) {

        List<CompletedDonation> donations =
                circuitBreakerFactory.create("deliveryService").run(
                    () -> deliveryClient.getCompletedDonations(
                            year, month, token),
                    error -> {
                        if (error instanceof HttpClientErrorException ex) {
                            throw new ResponseStatusException(
                                    ex.getStatusCode(),
                                    "Delivery Service rejected the request");
                        }

                        throw new ResponseStatusException(
                                HttpStatus.SERVICE_UNAVAILABLE,
                                "Delivery Service is temporarily unavailable");
                    }
                );

        if (donations == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response from Delivery Service");
        }

        int totalDonations = donations.size();

        long totalQuantity = donations.stream()
                .mapToLong(CompletedDonation::quantity)
                .sum();

        return new MonthlyReport(
                restaurant,
                year,
                month,
                totalDonations,
                totalQuantity,
                donations
        );
    }
}
