package com.mpulse.assignment.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class MeaningfulUseRunner implements CommandLineRunner {

    private static final String API_URL =
            "https://healthit.gov/data/open-api?source=Meaningful-Use-Acceleration-Scorecard.csv";

    record StateData(String state, String code, double hospPercentage, double cahPercentage) {
    }

    @Override
    public void run(String... args) throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("Failed to fetch data. HTTP Status: " + response.statusCode());
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        List<StateData> results = new ArrayList<>();

        for (JsonNode node : root) {
            String period = node.path("period").asText("");
            String region = node.path("region").asText("");
            String code = node.path("region_code").asText("");

            String hospPctText = node.path("pct_hospitals_mu").asText("");
            String cahPctText = node.path("pct_cah_small_rural_mu").asText("");

            if ("2014".equals(period) && !region.equalsIgnoreCase("National")) {
                double hospPct = hospPctText.isEmpty() ? 0.0 : parsePercentage(hospPctText);
                double cahPct = cahPctText.isEmpty() ? 0.0 : parsePercentage(cahPctText);
                results.add(new StateData(region, code, hospPct, cahPct));
            }
        }
        results.sort(Comparator.comparingDouble(StateData::hospPercentage).reversed());
        System.out.printf("%-25s %-10s %-20s %s%n", "State", "Code", "MU CEHRT % (2014)", "CAH_RURAL");
        System.out.println("-------------------------------------------------------------------");
        for (StateData data : results) {
            System.out.printf("%-25s  %-10s %6.2f%%              %6.2f%%%n", data.state(), data.code(), data.hospPercentage(), data.cahPercentage());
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
