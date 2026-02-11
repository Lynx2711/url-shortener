package com.example.urlshortener.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class CreateUrlRequest {
    @NotEmpty(message = "Original URL is required")
    @URL(message = "Invalid URL format")
    private String originalUrl;
    
    private String alias;
    private Long userId; // Optional for now, will be extracted from JWT later
}
