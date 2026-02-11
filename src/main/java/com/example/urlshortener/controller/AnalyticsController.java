package com.example.urlshortener.controller;

import com.example.urlshortener.dto.AnalyticsResponse;
import com.example.urlshortener.model.Url;
import com.example.urlshortener.model.User;
import com.example.urlshortener.repository.ClickRepository;
import com.example.urlshortener.repository.UrlRepository;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
public class AnalyticsController {

    private final UrlRepository urlRepository;
    private final ClickRepository clickRepository;

    @GetMapping("/{shortCode}/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics(@PathVariable String shortCode, @AuthenticationPrincipal User user) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("URL not found"));

        if (!url.getUser().getId().equals(user.getId())) {
             return ResponseEntity.status(403).build();
        }

        long totalClicks = clickRepository.countByUrl(url);
        
        // Fetch Aggregated Data
        Map<String, Long> byCountry = mapToMap(clickRepository.countClicksByCountry(url));
        
        // Parse user agent strings to simplified browser names
        // Note: The repository aggregation groups by raw string. 
        // Better implementation: Group by raw string in DB, then simplify in Java.
        Map<String, Long> byBrowser = new HashMap<>();
        List<Object[]> rawUserAgents = clickRepository.countClicksByUserAgent(url);
        for (Object[] row : rawUserAgents) {
            String rawClient = (String) row[0];
            Long count = (Long) row[1];
            String browserName = (rawClient != null) ? UserAgent.parseUserAgentString(rawClient).getBrowser().getGroup().getName() : "Unknown";
            byBrowser.put(browserName, byBrowser.getOrDefault(browserName, 0L) + count);
        }

        Map<String, Long> byDate = mapToDateMap(clickRepository.countClicksByDate(url, LocalDateTime.now().minusDays(7)));

        return ResponseEntity.ok(AnalyticsResponse.builder()
                .shortCode(shortCode)
                .originalUrl(url.getOriginalUrl())
                .totalClicks(totalClicks)
                .clicksByCountry(byCountry)
                .clicksByBrowser(byBrowser)
                .clicksByDate(byDate)
                .build());
    }

    private Map<String, Long> mapToMap(List<Object[]> rows) {
        Map<String, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            result.put((String) row[0], (Long) row[1]);
        }
        return result;
    }
    
    private Map<String, Long> mapToDateMap(List<Object[]> rows) {
        Map<String, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            result.put(row[0].toString(), (Long) row[1]);
        }
        return result;
    }
}
