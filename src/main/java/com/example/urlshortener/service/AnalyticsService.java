package com.example.urlshortener.service;

import com.example.urlshortener.model.Click;
import com.example.urlshortener.model.Url;
import com.example.urlshortener.repository.ClickRepository;
import com.example.urlshortener.repository.UrlRepository;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final ClickRepository clickRepository;
    private final UrlRepository urlRepository;

    @Async
    @Transactional
    public void recordClick(Url url, String ipAddress, String userAgentHeader, String referrer) {
        try {
            Click click = new Click();
            click.setUrl(url);
            click.setIpAddress(ipAddress);
            click.setReferrer(referrer);
            click.setUserAgent(userAgentHeader);
            click.setClickedAt(LocalDateTime.now());
            
            // Parse User Agent
            UserAgent userAgent = UserAgent.parseUserAgentString(userAgentHeader);
            String browser = userAgent.getBrowser().getName();
            String os = userAgent.getOperatingSystem().getName();
            // Store specific parts if needed, or just full string. For now storing full string in entity 
            // but we could extend Click entity to have browser/os columns.
            
            // Mock Geolocation for now (Real impl calls external API)
            click.setCountry(mockGeoLocation(ipAddress));

            clickRepository.save(click);

            // Increment click count on URL
            url.setClickCount(url.getClickCount() + 1);
            urlRepository.save(url);
            
        } catch (Exception e) {
            log.error("Failed to record click analytics", e);
        }
    }

    private String mockGeoLocation(String ip) {
        // Simple mock based on random or specific IPs
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) return "Localhost";
        return "United States";
    }
}
