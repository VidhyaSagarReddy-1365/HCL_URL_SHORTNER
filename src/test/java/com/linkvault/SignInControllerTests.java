package com.linkvault;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.linkvault.controller.SignInController;
import com.linkvault.dto.SignInRequest;
import com.linkvault.dto.UserResponse;
import com.linkvault.exception.DuplicateUsernameException;
import com.linkvault.service.UserRegistrationService;

@WebMvcTest(SignInController.class)
class SignInControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRegistrationService userRegistrationService;

    @Test
    void registersValidRequestAndDoesNotReturnPassword() throws Exception {
        when(userRegistrationService.register(any(SignInRequest.class)))
                .thenReturn(new UserResponse(1L, "VidyaSagar Reddy", LocalDateTime.parse("2026-12-04T00:00:00")));

        mockMvc.perform(post("/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "VidyaSagar Reddy",
                                  "password": "strong-password-123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("VidyaSagar Reddy"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void rejectsInvalidInputBeforeCallingService() throws Exception {
        mockMvc.perform(post("/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "bad  username",
                                  "password": "short"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(userRegistrationService, never()).register(any(SignInRequest.class));
    }

    @Test
    void returnsConflictForDuplicateUsername() throws Exception {
        when(userRegistrationService.register(any(SignInRequest.class)))
                .thenThrow(new DuplicateUsernameException("link_user"));

        mockMvc.perform(post("/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "link_user",
                                  "password": "secure-pass-123"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Username is already taken: link_user"));
    }
}
