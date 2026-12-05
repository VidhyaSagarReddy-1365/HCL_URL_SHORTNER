package com.linkvault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.linkvault.dto.SignInRequest;
import com.linkvault.entity.UserAccount;
import com.linkvault.exception.DuplicateUsernameException;
import com.linkvault.repository.UserAccountRepository;
import com.linkvault.service.UserRegistrationService;

class UserRegistrationServiceTests {

    private final UserAccountRepository userAccountRepository = org.mockito.Mockito.mock(UserAccountRepository.class);
    private final PasswordEncoder passwordEncoder = org.mockito.Mockito.mock(PasswordEncoder.class);
    private final UserRegistrationService service =
            new UserRegistrationService(userAccountRepository, passwordEncoder);

    @Test
    void storesTheEncodedPasswordAndTrimmedUsername() {
        when(userAccountRepository.existsByUsername("link_user")).thenReturn(false);
        when(passwordEncoder.encode("secure-pass-123")).thenReturn("bcrypt-hash");
        when(userAccountRepository.saveAndFlush(any(UserAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.register(request(" link_user ", "secure-pass-123"));

        org.mockito.ArgumentCaptor<UserAccount> accountCaptor =
                org.mockito.ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).saveAndFlush(accountCaptor.capture());
        UserAccount saved = accountCaptor.getValue();
        assertEquals("link_user", saved.getUsername());
        assertEquals("bcrypt-hash", ReflectionTestUtils.getField(saved, "passwordHash"));
        verify(passwordEncoder).encode("secure-pass-123");
    }

    @Test
    void rejectsAnExistingUsernameBeforeEncodingOrSaving() {
        when(userAccountRepository.existsByUsername("link_user")).thenReturn(true);

        assertThrows(
                DuplicateUsernameException.class,
                () -> service.register(request("link_user", "secure-pass-123"))
        );

        verify(passwordEncoder, never()).encode(any());
        verify(userAccountRepository, never()).saveAndFlush(any(UserAccount.class));
    }

    private SignInRequest request(String username, String password) {
        SignInRequest request = new SignInRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }
}
