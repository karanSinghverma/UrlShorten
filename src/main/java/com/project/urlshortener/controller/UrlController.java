package com.project.urlshortener.controller;

import com.project.urlshortener.service.UrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
 @RequestMapping("/api")
 public class UrlController {

        @Autowired
        private UrlService service;

    // 🔹 Create short URL
    @PostMapping("/shorten")
    public ResponseEntity<?> createShortUrl(@RequestBody Map<String, Object> body) {

        String url = (String) body.get("url");
        String customCode = (String) body.get("customCode");
        Integer expiryDays = body.get("expiryDays") != null
                ? (Integer) body.get("expiryDays")
                : null;

        String shortCode = service.createShortUrl(url, customCode, expiryDays);

        String shortUrl = "http://localhost:8080/" + shortCode;

        return ResponseEntity.ok(Map.of("shortUrl", shortUrl));
    }

    // 🔹 Redirect
    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        try {
            String originalUrl = service.getOriginalUrl(shortCode);

            return ResponseEntity
                    .status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, originalUrl)
                    .build();

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());   // 👈 THIS WILL SHOW ACTUAL ERROR
        }
    }

    // 🔹 Stats
    @GetMapping("/stats/{shortCode}")
    public ResponseEntity<?> getStats(@PathVariable String shortCode) {
        return ResponseEntity.ok(service.getStats(shortCode));
    }

    // 🔹 Delete
    @DeleteMapping("/{shortCode}")
    public ResponseEntity<?> deleteUrl(@PathVariable String shortCode) {
        service.deleteUrl(shortCode);
        return ResponseEntity.ok(Map.of("message", "URL Deleted Successfully"));
    }
}

