package com.linkvault.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.linkvault.entity.Url;

public interface UrlRepository extends JpaRepository<Url, Long> {

    boolean existsByShortCode(String shortCode);

    Optional<Url> findByShortCode(String shortCode);
}
