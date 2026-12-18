package com.mpulse.assignment.service.impl;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mpulse.assignment.exception.MeaningfulUseDataException;
import com.mpulse.assignment.service.MeaningfulUseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
public class MeaningfulUseServiceImpl implements MeaningfulUseService {

    private final String apiUrl;
    private final HttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public MeaningfulUseServiceImpl(
            @Value("${meaningful-use.api-url}") String apiUrl) {

        this.apiUrl = apiUrl;
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public record StateData(String state, String code, double hospPercentage, double cahPercentage) {}

    @Override
    public List<StateData> getMeaningfulUseData(String year) {

        validateYear(year);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .GET()
                .build();
        try {
            log.debug("Calling HealthIT API: {}", apiUrl);
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            log.info("HealthIT API responded with status={} for year={}", response.statusCode(), year);
            if (response.statusCode() != 200) {
                throw new MeaningfulUseDataException("Failed to fetch data. HTTP Status: " + response.statusCode());
            }

            JsonNode root = mapper.readTree(response.body());
            if (!root.isArray()) {
                log.error("Unexpected non-array JSON response from HealthIT API");
                throw new MeaningfulUseDataException("Unexpected response format from HealthIT API.");
            }

            List<StateData> results = new ArrayList<>();
            for (JsonNode node : root) {
                String period = node.path("period").asText("");
                String region = node.path("region").asText("");
                String code = node.path("region_code").asText("");
                String pctText = node.path("pct_hospitals_mu").asText("");
                String cahText = node.path("pct_cah_small_rural_mu").asText("");

                if (year.equals(period) && !region.equalsIgnoreCase("National")) {
                    double pct = pctText.isEmpty() ? 0.0 : parsePercentage(pctText);
                    double cahPct = cahText.isEmpty() ? 0.0 : parsePercentage(cahText);
                    results.add(new StateData(region, code, pct, cahPct));
                }
            }

            results.sort(Comparator.comparingDouble(StateData::hospPercentage)
                    .reversed());
            log.debug("Filtered and sorted {} state records for year={}", results.size(), year);
            return results;
        } catch (MeaningfulUseDataException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while calling HealthIT API for year={}", year, e);            throw new MeaningfulUseDataException("Request to HealthIT API was interrupted.", e);
        } catch (IOException e) {
            log.error("I/O error while communicating with HealthIT API for year={}", year, e);
            throw new MeaningfulUseDataException("Failed to communicate with or parse HealthIT API response.", e);
        }
    }

    private static void validateYear(String year) {
        if (year == null || !year.matches("\\d{4}")) {
            log.warn("Invalid year parameter received: {}", year);
            throw new IllegalArgumentException("Year must be a 4-digit value (e.g., 2014).");
        }
    }

    private double parsePercentage(String value) {
        try {
            double pct = Double.parseDouble(value);
            return (pct <= 1.0 && pct > 0.0) ? pct * 100.0 : pct;
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }
}
