package com.linkvault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.linkvault.dto.LoginResponse;
import com.linkvault.dto.SignInRequest;
import com.linkvault.entity.UserAccount;
import com.linkvault.exception.InvalidCredentialsException;
import com.linkvault.repository.UserAccountRepository;
import com.linkvault.service.UserAuthenticationService;

class UserAuthenticationServiceTests {

    private final UserAccountRepository userAccountRepository =
            org.mockito.Mockito.mock(UserAccountRepository.class);
    private final PasswordEncoder passwordEncoder = org.mockito.Mockito.mock(PasswordEncoder.class);
    private final UserAuthenticationService service =
            new UserAuthenticationService(userAccountRepository, passwordEncoder);

    @Test
    void acceptsMatchingPasswordHash() {
        UserAccount user = new UserAccount("link_user", "$2a$12$stored-hash");
        when(userAccountRepository.findByUsername("link_user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secure-pass-123", "$2a$12$stored-hash")).thenReturn(true);

        LoginResponse response = service.login(request(" link_user ", "secure-pass-123"));

        assertEquals(true, response.isSuccess());
        assertEquals("Login successful", response.getMessage());
        assertEquals("link_user", response.getUser().getUsername());
        verify(passwordEncoder).matches("secure-pass-123", "$2a$12$stored-hash");
    }

    @Test
    void rejectsIncorrectPassword() {
        UserAccount user = new UserAccount("link_user", "$2a$12$stored-hash");
        when(userAccountRepository.findByUsername("link_user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "$2a$12$stored-hash")).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> service.login(request("link_user", "wrong-password"))
        );
    }

    @Test
    void rejectsUnknownUsernameWithoutCheckingPassword() {
        when(userAccountRepository.findByUsername("missing_user")).thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> service.login(request("missing_user", "secure-pass-123"))
        );

        verify(passwordEncoder, never()).matches(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString());
    }

    private SignInRequest request(String username, String password) {
        SignInRequest request = new SignInRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }
}
