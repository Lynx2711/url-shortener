package com.example.urlshortener.controller;

import com.example.urlshortener.dto.CreateUrlRequest;
import com.example.urlshortener.dto.UrlResponse;
import com.example.urlshortener.model.Url;
import com.example.urlshortener.model.User;
import com.example.urlshortener.service.UrlService;
import com.example.urlshortener.service.Base62Service; 
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal; 
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URI;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;
    private final com.example.urlshortener.service.AnalyticsService analyticsService;

    // Public endpoint for redirection
    @GetMapping("/{shortCode}")
    public void redirect(@PathVariable String shortCode, 
                         jakarta.servlet.http.HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        Optional<Url> urlOpt = urlService.getOriginalUrl(shortCode);
        if (urlOpt.isPresent()) {
            Url url = urlOpt.get();
            
            // Async analytics recording
            analyticsService.recordClick(
                url, 
                request.getRemoteAddr(), 
                request.getHeader("User-Agent"), 
                request.getHeader("Referer")
            );

            response.sendRedirect(url.getOriginalUrl());
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "URL not found");
        }
    }

    // Authenticated endpoint to create short URL
    @PostMapping("/api/urls")
    public ResponseEntity<UrlResponse> shortenUrl(@Valid @RequestBody CreateUrlRequest request, 
                                                  @AuthenticationPrincipal User user) { // User injected by Spring Security
        if (user == null) {
             // For now, during Phase 2 before Auth is fully set up, we might need a workaround for testing
             // return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UrlResponse response = urlService.shortenUrl(request, user);
        return ResponseEntity.created(URI.create(response.getShortUrl())).body(response);
    }
    
    // Authenticated endpoint to delete URL
    @DeleteMapping("/api/urls/{shortCode}")
    public ResponseEntity<Void> deleteUrl(@PathVariable String shortCode, @AuthenticationPrincipal User user) {
        urlService.deleteUrl(shortCode, user);
        return ResponseEntity.noContent().build();
    }
}
