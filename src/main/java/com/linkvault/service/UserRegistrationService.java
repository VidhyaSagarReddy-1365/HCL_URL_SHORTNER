package com.linkvault.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linkvault.dto.SignInRequest;
import com.linkvault.dto.UserResponse;
import com.linkvault.entity.UserAccount;
import com.linkvault.exception.DuplicateUsernameException;
import com.linkvault.repository.UserAccountRepository;

@Service
public class UserRegistrationService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(SignInRequest request) {
        String username = request.getUsername().trim();
        if (userAccountRepository.existsByUsername(username)) {
            throw new DuplicateUsernameException(username);
        }

        UserAccount user = new UserAccount(
                username,
                passwordEncoder.encode(request.getPassword())
        );

        try {
            UserAccount saved = userAccountRepository.saveAndFlush(user);
            return new UserResponse(saved.getId(), saved.getUsername(), saved.getCreatedAt());
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateUsernameException(username);
        }
    }
}
