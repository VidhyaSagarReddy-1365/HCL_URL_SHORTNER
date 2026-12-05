package com.linkvault.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linkvault.dto.LoginResponse;
import com.linkvault.dto.SignInRequest;
import com.linkvault.dto.UserResponse;
import com.linkvault.entity.UserAccount;
import com.linkvault.exception.InvalidCredentialsException;
import com.linkvault.repository.UserAccountRepository;

@Service
public class UserAuthenticationService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAuthenticationService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(SignInRequest request) {
        UserAccount user = userAccountRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getCreatedAt()
        );
        return new LoginResponse(true, "Login successful", userResponse);
    }
}
