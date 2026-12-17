package com.mpulse.assignment.integration;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MeaningfulUseIntegrationTest {

    private static final MockWebServer mockWebServer = new MockWebServer();

    static {
        try {
            mockWebServer.start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add(
                "meaningful-use.api-url",
                () -> mockWebServer.url("/").toString()
        );
    }

    @AfterAll
    static void shutdown() throws Exception {
        mockWebServer.shutdown();
    }

    @BeforeEach
    void enqueueResponse() {
        // Each test enqueues its own response.
    }

    @Test
    void getMeaningfulUse_ValidData_ReturnsFilteredAndSortedResults()
            throws Exception {

        String response = """
            [
              {
                "period": "2014",
                "region": "Texas",
                "region_code": "TX",
                "pct_hospitals_mu": "85.0",
                "pct_cah_small_rural_mu": "70.0"
              },
              {
                "period": "2014",
                "region": "Vermont",
                "region_code": "VT",
                "pct_hospitals_mu": "100.0",
                "pct_cah_small_rural_mu": "100.0"
              },
              {
                "period": "2014",
                "region": "National",
                "region_code": "US",
                "pct_hospitals_mu": "90.0",
                "pct_cah_small_rural_mu": "80.0"
              },
              {
                "period": "2015",
                "region": "California",
                "region_code": "CA",
                "pct_hospitals_mu": "95.0",
                "pct_cah_small_rural_mu": "90.0"
              },
              {
                "period": "2014",
                "region": "California",
                "region_code": "CA",
                "pct_hospitals_mu": "92.0",
                "pct_cah_small_rural_mu": "88.0"
              }
            ]
            """;

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody(response)
        );

        mockMvc.perform(get("/v1/meaningful-use")
                        .param("year", "2014"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(3))
                .andExpect(jsonPath("$[0].state").value("Vermont"))
                .andExpect(jsonPath("$[1].state").value("California"))
                .andExpect(jsonPath("$[2].state").value("Texas"))
                .andExpect(jsonPath("$[0].hospPercentage").value(100.0))
                .andExpect(jsonPath("$[1].hospPercentage").value(92.0))
                .andExpect(jsonPath("$[2].hospPercentage").value(85.0));
    }

    @Test
    void getMeaningfulUse_ExternalApiFailure_Returns502()
            throws Exception {

        mockWebServer.enqueue(
                new MockResponse().setResponseCode(503)
        );

        mockMvc.perform(get("/v1/meaningful-use"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502));
    }

    @Test
    void getMeaningfulUse_InvalidYear_Returns400()
            throws Exception {

        mockMvc.perform(get("/v1/meaningful-use")
                        .param("year", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}

