package com.mpulse.assignment.service;

import com.mpulse.assignment.exception.MeaningfulUseDataException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MeaningfulUseServiceTest {

    @Mock
    private HttpClient mockHttpClient;

    @Mock
    private HttpResponse<String> mockHttpResponse;

    private MeaningfulUseService service;

    @BeforeEach
    void setUp() {
        service = new MeaningfulUseService("http://localhost:8080/mock-api");

        ReflectionTestUtils.setField(service, "client", mockHttpClient);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"201", "20145", "abcd", "20a4", " "})
    void getMeaningfulUseData_InvalidYear_ThrowsIllegalArgumentException(String invalidYear) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.getMeaningfulUseData(invalidYear)
        );
        assertEquals("Year must be a 4-digit value (e.g., 2014).", ex.getMessage());
        verifyNoInteractions(mockHttpClient);
    }

    @Test
    void getMeaningfulUseData_Success_FiltersAndSortsDescending() throws Exception {
        String json = """
                [
                  {
                    "period": "2014",
                    "region": "National",
                    "region_code": "US",
                    "pct_hospitals_mu": "0.95",
                    "pct_cah_small_rural_mu": "0.90"
                  },
                  {
                    "period": "2013",
                    "region": "California",
                    "region_code": "CA",
                    "pct_hospitals_mu": "0.80",
                    "pct_cah_small_rural_mu": "0.75"
                  },
                  {
                    "period": "2014",
                    "region": "Texas",
                    "region_code": "TX",
                    "pct_hospitals_mu": "0.85",
                    "pct_cah_small_rural_mu": "0.70"
                  },
                  {
                    "period": "2014",
                    "region": "Vermont",
                    "region_code": "VT",
                    "pct_hospitals_mu": "1.0",
                    "pct_cah_small_rural_mu": "95.5"
                  }
                ]
                """;

        when(mockHttpResponse.statusCode()).thenReturn(200);
        when(mockHttpResponse.body()).thenReturn(json);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockHttpResponse);

        List<MeaningfulUseService.StateData> result = service.getMeaningfulUseData("2014");

        assertEquals(2, result.size());
        assertEquals("Vermont", result.get(0).state());
        assertEquals("VT", result.get(0).code());
        assertEquals(100.0, result.get(0).hospPercentage());
        assertEquals(95.5, result.get(0).cahPercentage());

        assertEquals("Texas", result.get(1).state());
        assertEquals("TX", result.get(1).code());
        assertEquals(85.0, result.get(1).hospPercentage());
        assertEquals(70.0, result.get(1).cahPercentage());
    }

    @Test
    void getMeaningfulUseData_EmptyZeroAndInvalidPercentages_HandledGracefully() throws Exception {
        String json = """
                [
                  {
                    "period": "2014",
                    "region": "EmptyState",
                    "region_code": "ES",
                    "pct_hospitals_mu": "",
                    "pct_cah_small_rural_mu": ""
                  },
                  {
                    "period": "2014",
                    "region": "ZeroState",
                    "region_code": "ZS",
                    "pct_hospitals_mu": "0.0",
                    "pct_cah_small_rural_mu": "0"
                  },
                  {
                    "period": "2014",
                    "region": "BadNumberState",
                    "region_code": "BS",
                    "pct_hospitals_mu": "N/A",
                    "pct_cah_small_rural_mu": "invalid"
                  }
                ]
                """;

        when(mockHttpResponse.statusCode()).thenReturn(200);
        when(mockHttpResponse.body()).thenReturn(json);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockHttpResponse);

        List<MeaningfulUseService.StateData> result = service.getMeaningfulUseData("2014");

        assertEquals(3, result.size());
        assertEquals("BadNumberState", result.get(2).state());
        assertEquals(-1.0, result.get(2).hospPercentage());
        assertEquals(-1.0, result.get(2).cahPercentage());
    }

    @Test
    void getMeaningfulUseData_Non200Status_ThrowsMeaningfulUseDataException() throws Exception {
        when(mockHttpResponse.statusCode()).thenReturn(503);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockHttpResponse);

        MeaningfulUseDataException ex = assertThrows(
                MeaningfulUseDataException.class,
                () -> service.getMeaningfulUseData("2014")
        );
        assertEquals("Failed to fetch data. HTTP Status: 503", ex.getMessage());
    }

    @Test
    void getMeaningfulUseData_NonArrayJson_ThrowsMeaningfulUseDataException() throws Exception {
        when(mockHttpResponse.statusCode()).thenReturn(200);
        when(mockHttpResponse.body()).thenReturn("{\"error\": \"unexpected\"}");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockHttpResponse);

        MeaningfulUseDataException ex = assertThrows(
                MeaningfulUseDataException.class,
                () -> service.getMeaningfulUseData("2014")
        );
        assertEquals("Unexpected response format from HealthIT API.", ex.getMessage());
    }

    @Test
    void getMeaningfulUseData_IOException_ThrowsMeaningfulUseDataException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Connection reset"));

        MeaningfulUseDataException ex = assertThrows(
                MeaningfulUseDataException.class,
                () -> service.getMeaningfulUseData("2014")
        );
        assertEquals("Failed to communicate with or parse HealthIT API response.", ex.getMessage());
        assertInstanceOf(IOException.class, ex.getCause());
    }

    @Test
    void getMeaningfulUseData_InterruptedException_ThrowsMeaningfulUseDataExceptionAndRestoresInterrupt() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("Thread interrupted"));

        MeaningfulUseDataException ex = assertThrows(
                MeaningfulUseDataException.class,
                () -> service.getMeaningfulUseData("2014")
        );
        assertEquals("Request to HealthIT API was interrupted.", ex.getMessage());
        assertTrue(Thread.interrupted()); // Verify flag was restored and clear it for subsequent tests
    }
}