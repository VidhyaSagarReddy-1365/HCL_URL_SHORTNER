package com.linkvault;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.linkvault.controller.ShortUrlRedirectController;
import com.linkvault.service.UrlService;

@WebMvcTest(ShortUrlRedirectController.class)
class ShortUrlRedirectControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UrlService urlService;

    @Test
    void redirectsToTheOriginalUrl() throws Exception {
        when(urlService.resolveRedirectUrl("abc12345")).thenReturn("https://example.com");

        mockMvc.perform(get("/abc12345"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com"));

        verify(urlService).resolveRedirectUrl("abc12345");
    }
}
