package com.example.urlshortener.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class AnalyticsResponse {
    private long totalClicks;
    private Map<String, Long> clicksByCountry;
    private Map<String, Long> clicksByBrowser;
    private Map<String, Long> clicksByDate;
    private String shortCode;
    private String originalUrl;
}
