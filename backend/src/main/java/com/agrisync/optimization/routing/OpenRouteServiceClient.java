package com.agrisync.optimization.routing;

import com.agrisync.config.AppProperties;
import com.agrisync.exception.ExternalServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Component
public class OpenRouteServiceClient {
    private static final Logger log = LoggerFactory.getLogger(OpenRouteServiceClient.class);

    private final RestClient restClient;
    private final AppProperties appProperties;

    public OpenRouteServiceClient(RestClient openRouteRestClient, AppProperties appProperties) {
        this.restClient = openRouteRestClient;
        this.appProperties = appProperties;
    }

    public RoutingResult fetchRoadDistance(BigDecimal originLat,
                                           BigDecimal originLng,
                                           BigDecimal destLat,
                                           BigDecimal destLng,
                                           String profile) {
        String apiKey = appProperties.getOrs().getApiKey();
        if (apiKey == null || apiKey.isBlank() || "your_openrouteservice_key".equals(apiKey)) {
            throw new ExternalServiceException("OpenRouteService API key is not configured on the backend.");
        }
        Map<String, Object> payload = Map.of(
                "coordinates", List.of(
                        List.of(originLng.doubleValue(), originLat.doubleValue()),
                        List.of(destLng.doubleValue(), destLat.doubleValue())
                )
        );
        try {
            JsonNode root = restClient.post()
                    .uri("/v2/directions/{profile}", profile)
                    .header("Authorization", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(JsonNode.class);

            if (root == null || !root.has("routes") || !root.get("routes").isArray() || root.get("routes").isEmpty()) {
                throw new ExternalServiceException("OpenRouteService returned no drivable route for the selected coordinates.");
            }
            JsonNode summary = root.get("routes").get(0).path("summary");
            if (summary.isMissingNode() || !summary.has("distance") || !summary.has("duration")) {
                throw new ExternalServiceException("OpenRouteService response did not contain distance or duration summary.");
            }
            BigDecimal distanceMeters = BigDecimal.valueOf(summary.get("distance").asDouble());
            BigDecimal durationSeconds = BigDecimal.valueOf(summary.get("duration").asDouble());

            BigDecimal distanceKm = distanceMeters.divide(BigDecimal.valueOf(1000), 3, RoundingMode.HALF_UP);
            BigDecimal durationMinutes = durationSeconds.divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
            return new RoutingResult(distanceKm, durationMinutes, false, "OPENROUTESERVICE");
        } catch (RestClientException ex) {
            log.error("OpenRouteService API call failed: {}", ex.getMessage());
            throw new ExternalServiceException("Road routing service is currently unavailable. Please try again later.");
        }
    }
}
