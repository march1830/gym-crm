package com.yourcompany.gym.actuator;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class ExternalApiServiceHealthIndicator implements HealthIndicator {

    private static final String EXTERNAL_API_URL = "https://api.publicapis.org/random";
    private final RestTemplate restTemplate;

    public ExternalApiServiceHealthIndicator(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Health health() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(EXTERNAL_API_URL, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return Health.up().withDetail("url", EXTERNAL_API_URL).withDetail("status", "Available").build();
            }
            return Health.down()
                    .withDetail("url", EXTERNAL_API_URL)
                    .withDetail("status", "Unavailable")
                    .withDetail("http_status", response.getStatusCode())
                    .build();
        } catch (RestClientException e) {
            return Health.down(e)
                    .withDetail("url", EXTERNAL_API_URL)
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
