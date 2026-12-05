package com.linkvault.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.linkvault.entity.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    boolean existsByUsername(String username);

    Optional<UserAccount> findByUsername(String username);
}
