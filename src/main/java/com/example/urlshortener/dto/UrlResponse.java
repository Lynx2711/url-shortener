package com.example.urlshortener.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UrlResponse {
    private String originalUrl;
    private String shortUrl;
    private String shortCode;
    private LocalDateTime expiresAt;
    private long clickCount;
}
