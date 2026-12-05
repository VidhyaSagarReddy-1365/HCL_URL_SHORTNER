package com.linkvault.service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.entity.Url;
import com.linkvault.enums.UrlStatus;
import com.linkvault.repository.UrlRepository;

@Service
public class UrlService {

    private static final int MAX_GENERATION_ATTEMPTS = 10;
    private static final Pattern SHORT_CODE_PATTERN = Pattern.compile("^[a-zA-Z0-9]{8}$");

    private final UrlRepository urlRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final String baseUrl;

    public UrlService(
            UrlRepository urlRepository,
            ShortCodeGenerator shortCodeGenerator,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl
    ) {
        this.urlRepository = urlRepository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {
        String shortCode = generateUniqueShortCode();
        Url saved = urlRepository.save(
                new Url(request.getOriginalUrl().trim(), shortCode, request.getExpiresAt())
        );

        return new UrlResponse(
                saved.getId(),
                saved.getOriginalUrl(),
                saved.getShortCode(),
                baseUrl + "/" + saved.getShortCode(),
                saved.getActive(),
                UrlStatus.ACTIVE,
                saved.getClickCount(),
                saved.getCreatedAt(),
                saved.getUpdatedAt(),
                saved.getExpiresAt(),
                saved.getLastAccessedAt()
        );
    }

    @Transactional
    public String resolveRedirectUrl(String shortCode) {
        if (!SHORT_CODE_PATTERN.matcher(shortCode).matches()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found");
        }

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found"));

        if (!Boolean.TRUE.equals(url.getActive())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Short URL is disabled");
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (url.getExpiresAt() != null && !url.getExpiresAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.GONE, "Short URL has expired");
        }

        url.recordClick(now);
        return url.getOriginalUrl();
    }

    private String generateUniqueShortCode() {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String candidate = shortCodeGenerator.generate();
            if (!urlRepository.existsByShortCode(candidate)) {
                return candidate;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique short code after " + MAX_GENERATION_ATTEMPTS + " attempts"
        );
    }
}
