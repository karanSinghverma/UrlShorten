package com.project.urlshortener.service;

import com.project.urlshortener.dto.UrlStatsResponse;
import com.project.urlshortener.entity.UrlMapping;
import com.project.urlshortener.repository.UrlRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Random;




@Service
public class UrlService {
    @Autowired
    private UrlRepository repository;
    private static final Logger logger = LoggerFactory.getLogger(UrlService.class);

    // 🔹 Redirect + Click Count + Expiry
    public String getOriginalUrl(String shortCode) {

        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "URL not found"));

        // ✅ Expiry check
        if (mapping.getExpiryAt() != null &&
                mapping.getExpiryAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "URL expired");
        }

        // ✅ Click count safe update
        Long count = mapping.getClickCount() == null ? 0L : mapping.getClickCount();
        mapping.setClickCount(count + 1);
        repository.save(mapping);

        String url = mapping.getOriginalUrl();

        if (!url.startsWith("http")) {
            url = "https://" + url;
        }

        logger.info("Redirecting {} -> {}", shortCode, url);

        return url;
    }

    // 🔹 Create Short URL
    public String createShortUrl(String url, String customCode, Integer expiryDays) {

        if (url == null || url.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL cannot be empty");
        }

        // Normalize
        if (!url.startsWith("http")) {
            url = "https://" + url;
        }

        String shortCode;

        if (customCode != null && !customCode.isEmpty()) {

            if (repository.findByShortCode(customCode).isPresent()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Custom short code already exists");
            }

            shortCode = customCode;

        } else {
            shortCode = generateRandomCode();
        }

        UrlMapping mapping = new UrlMapping();
        mapping.setOriginalUrl(url);
        mapping.setShortCode(shortCode);
        mapping.setClickCount(0L);
        mapping.setCreatedAt(LocalDateTime.now());

        // ✅ Expiry logic (FIXED POSITION)
        if (expiryDays != null && expiryDays > 0) {
            mapping.setExpiryAt(LocalDateTime.now().plusDays(expiryDays));
        }

        repository.save(mapping);

        logger.info("Created short URL: {}", shortCode);

        return shortCode; // ✅ only return code
    }

    // 🔹 Stats API
    public UrlStatsResponse getStats(String shortCode) {

        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "URL not found"));

        UrlStatsResponse response = new UrlStatsResponse();
        response.setOriginalUrl(mapping.getOriginalUrl());
        response.setShortCode(mapping.getShortCode());
        response.setClickCount(mapping.getClickCount());
        response.setCreatedAt(mapping.getCreatedAt());
        response.setExpiryAt(mapping.getExpiryAt());

        return response;
    }

    // 🔹 Random generator
    private String generateRandomCode() {

        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder shortCode = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 6; i++) {
            shortCode.append(chars.charAt(random.nextInt(chars.length())));
        }

        return shortCode.toString();
    }
    // 🔹 Delete
    public void deleteUrl(String shortCode) {

        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "URL not found"));

        repository.delete(mapping);
    }

}
