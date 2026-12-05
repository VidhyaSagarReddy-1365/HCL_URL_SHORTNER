package com.linkvault;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.linkvault.controller.UrlController;
import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.enums.UrlStatus;
import com.linkvault.service.UrlService;

@WebMvcTest(UrlController.class)
class UrlControllerValidationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UrlService urlService;

    @Test
    void acceptsValidRequestAndLegacyExpirationProperty() throws Exception {
        LocalDateTime expiresAt = LocalDateTime.of(2099, 1, 1, 0, 0);
        when(urlService.createShortUrl(any(CreateUrlRequest.class))).thenReturn(
                new UrlResponse(
                        1L,
                        "https://example.com",
                        "abc12345",
                        "http://localhost:8080/abc12345",
                        true,
                        UrlStatus.ACTIVE,
                        0L,
                        LocalDateTime.now(),
                        LocalDateTime.now(),
                        expiresAt,
                        null
                )
        );

        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalUrl": "https://example.com",
                                  "expireAt": "2099-01-01T00:00:00"
                                }
                                """))
                .andExpect(status().isCreated());

        ArgumentCaptor<CreateUrlRequest> requestCaptor = forClass(CreateUrlRequest.class);
        verify(urlService).createShortUrl(requestCaptor.capture());
        assertEquals(expiresAt, requestCaptor.getValue().getExpiresAt());
    }

    @Test
    void rejectsBlankAndInvalidOriginalUrl() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"originalUrl": "  "}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"originalUrl": " ftp://example.com "}
                                """))
                .andExpect(status().isBadRequest());

        verify(urlService, never()).createShortUrl(any(CreateUrlRequest.class));
    }

    @Test
    void rejectsExpirationInThePast() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalUrl": "https://example.com",
                                  "expiresAt": "2000-01-01T00:00:00"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(urlService, never()).createShortUrl(any(CreateUrlRequest.class));
    }
}
