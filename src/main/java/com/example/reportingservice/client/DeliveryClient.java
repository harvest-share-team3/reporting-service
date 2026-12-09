package com.example.reportingservice.client;

import com.example.reportingservice.model.CompletedDonation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class DeliveryClient {

    private final RestClient restClient;

    public DeliveryClient(
            @Value("${delivery.service.url}") String deliveryUrl) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        this.restClient = RestClient.builder()
                .baseUrl(deliveryUrl)
                .requestFactory(factory)
                .build();
    }

    public List<CompletedDonation> getCompletedDonations(
            int year, int month, String token) {

        return restClient.get()
                .uri("/deliveries/completed?year={year}&month={month}",
                        year, month)
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .body(new ParameterizedTypeReference<
                        List<CompletedDonation>>() {});
    }
}
