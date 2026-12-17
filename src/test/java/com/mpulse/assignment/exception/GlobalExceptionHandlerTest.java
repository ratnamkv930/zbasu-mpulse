package com.mpulse.assignment.exception;

import com.mpulse.assignment.dto.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleInvalidInput_ReturnsBadRequest() {
        ResponseEntity<ErrorResponse> response =
                handler.handleInvalidInput(new IllegalArgumentException("Bad year"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().status());
        assertEquals("Bad Request", response.getBody().error());
        assertEquals("Bad year", response.getBody().message());
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void handleDataFetchError_ReturnsBadGateway() {
        ResponseEntity<ErrorResponse> response =
                handler.handleDataFetchError(new MeaningfulUseDataException("API failed", new RuntimeException()));

        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(502, response.getBody().status());
        assertEquals("Bad Gateway", response.getBody().error());
        assertEquals("API failed", response.getBody().message());
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void handleUnexpectedError_ReturnsInternalServerError() {
        ResponseEntity<ErrorResponse> response =
                handler.handleUnexpectedError(new RuntimeException("Something broke"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().status());
        assertEquals("Internal Server Error", response.getBody().error());
        assertEquals("An unexpected error occurred while processing the request.", response.getBody().message());
        assertNotNull(response.getBody().timestamp());
    }
}
