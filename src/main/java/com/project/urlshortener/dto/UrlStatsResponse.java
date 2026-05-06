package com.project.urlshortener.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
public class UrlStatsResponse {

        private String originalUrl;
        private String shortCode;
        private long clickCount;
        private LocalDateTime createdAt;
        private LocalDateTime expiryAt;
    }
