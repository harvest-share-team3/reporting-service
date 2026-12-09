package com.example.reportingservice.client;

import com.example.reportingservice.model.CompletedDonation;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class DeliveryClientTest {

    @Test
    void retrievesCompletedDonations() throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress("localhost", 0), 0);

        AtomicReference<String> receivedToken =
                new AtomicReference<>();

        AtomicReference<String> receivedQuery =
                new AtomicReference<>();

        server.createContext("/deliveries/completed", exchange -> {

            receivedToken.set(
                    exchange.getRequestHeaders()
                            .getFirst("Authorization"));

            receivedQuery.set(
                    exchange.getRequestURI().getQuery());

            String response = """
                [
                    {
                        "donationId": 1,
                        "title": "Bread",
                        "quantity": 20,
                        "category": "Bakery",
                        "shelter": "Shelter A",
                        "completedAt": "2026-12-05T12:00:00Z"
                    }
                ]
                """;

            byte[] bytes =
                    response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders()
                    .set("Content-Type", "application/json");

            exchange.sendResponseHeaders(200, bytes.length);

            try (var output = exchange.getResponseBody()) {
                output.write(bytes);
            }
        });

        server.start();

        try {
            DeliveryClient client = new DeliveryClient(
                    "http://localhost:" + server.getAddress().getPort());

            List<CompletedDonation> donations =
                    client.getCompletedDonations(
                            2026, 12, "test-token");

            assertEquals(1, donations.size());
            assertEquals("Bread", donations.get(0).title());
            assertEquals(20, donations.get(0).quantity());

            assertEquals("Bearer test-token", receivedToken.get());
            assertEquals("year=2026&month=12", receivedQuery.get());

        } finally {
            server.stop(0);
        }
    }
}
