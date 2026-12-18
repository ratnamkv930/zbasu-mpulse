package com.mpulse.assignment.controller;

import com.mpulse.assignment.exception.GlobalExceptionHandler;
import com.mpulse.assignment.exception.MeaningfulUseDataException;
import com.mpulse.assignment.service.impl.MeaningfulUseServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MeaningfulUseController.class)
@Import(GlobalExceptionHandler.class)
class MeaningfulUseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MeaningfulUseServiceImpl service;

    @Test
    void getByYear_DefaultYear2014_ReturnsOk() throws Exception {
        List<MeaningfulUseServiceImpl.StateData> mockData = List.of(
                new MeaningfulUseServiceImpl.StateData("Vermont", "VT", 100.0, 100.0),
                new MeaningfulUseServiceImpl.StateData("Texas", "TX", 85.0, 70.0)
        );
        when(service.getMeaningfulUseData("2014")).thenReturn(mockData);

        mockMvc.perform(get("/v1/meaningful-use"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].state").value("Vermont"))
                .andExpect(jsonPath("$[0].code").value("VT"))
                .andExpect(jsonPath("$[0].hospPercentage").value(100.0))
                .andExpect(jsonPath("$[0].cahPercentage").value(100.0));

        verify(service).getMeaningfulUseData("2014");
    }

    @Test
    void getByYear_CustomYear_ReturnsOk() throws Exception {
        when(service.getMeaningfulUseData("2015")).thenReturn(List.of());

        mockMvc.perform(get("/v1/meaningful-use").param("year", "2015"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));

        verify(service).getMeaningfulUseData("2015");
    }

    @Test
    void getByYear_InvalidYear_Returns400BadRequest() throws Exception {
        when(service.getMeaningfulUseData("abc"))
                .thenThrow(new IllegalArgumentException("Year must be a 4-digit value (e.g., 2014)."));

        mockMvc.perform(get("/v1/meaningful-use").param("year", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Year must be a 4-digit value (e.g., 2014)."))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getByYear_ExternalApiFailure_Returns502BadGateway() throws Exception {
        when(service.getMeaningfulUseData("2014"))
                .thenThrow(new MeaningfulUseDataException("Failed to fetch data. HTTP Status: 503"));

        mockMvc.perform(get("/v1/meaningful-use"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.error").value("Bad Gateway"))
                .andExpect(jsonPath("$.message").value("Failed to fetch data. HTTP Status: 503"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getByYear_UnexpectedException_Returns500InternalServerError() throws Exception {
        when(service.getMeaningfulUseData("2014"))
                .thenThrow(new RuntimeException("Unexpected crash"));

        mockMvc.perform(get("/v1/meaningful-use"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred while processing the request."))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}