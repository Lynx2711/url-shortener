package com.example.urlshortener.service;

import com.example.urlshortener.dto.CreateUrlRequest;
import com.example.urlshortener.dto.UrlResponse;
import com.example.urlshortener.model.Url;
import com.example.urlshortener.model.User;
import com.example.urlshortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UrlServiceImpl implements UrlService {

    private final UrlRepository urlRepository;
    private final Base62Service base62Service;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${app.base-url}")
    private String baseUrl;

    private static final String CACHE_KEY_PREFIX = "url:";

    @Override
    @Transactional
    public UrlResponse shortenUrl(CreateUrlRequest request, User user) {
        // Check if alias is present and unique
        if (request.getAlias() != null && !request.getAlias().isEmpty()) {
            if (urlRepository.existsByShortCode(request.getAlias())) {
                throw new IllegalArgumentException("Alias already exists");
            }
        }

        Url url = new Url();
        url.setOriginalUrl(request.getOriginalUrl());
        url.setUser(user);
        url.setExpiresAt(LocalDateTime.now().plusMonths(1)); // Default 1 month expiry
        
        // Save first to get ID for Base62 encoding if alias is null
        // Note: For custom alias, we use it directly. For auto-generated, we might need a strategy.
        // Simple strategy: Save, get ID, encode ID. If user provided alias, use that.
        
        Url savedUrl = urlRepository.save(url);
        
        String shortCode;
        if (request.getAlias() != null && !request.getAlias().isEmpty()) {
            shortCode = request.getAlias();
        } else {
            shortCode = base62Service.encode(savedUrl.getId());
        }
        
        savedUrl.setShortCode(shortCode);
        savedUrl = urlRepository.save(savedUrl);

        // Cache the result
        cacheUrl(shortCode, savedUrl);

        return mapToResponse(savedUrl);
    }

    @Override
    public Optional<Url> getOriginalUrl(String shortCode) {
        // Try Cache
        Url cachedUrl = (Url) redisTemplate.opsForValue().get(CACHE_KEY_PREFIX + shortCode);
        if (cachedUrl != null) {
            return Optional.of(cachedUrl);
        }

        // DB Lookup
        Optional<Url> urlOpt = urlRepository.findByShortCode(shortCode);
        
        // Update Cache if found
        urlOpt.ifPresent(url -> cacheUrl(shortCode, url));
        
        return urlOpt;
    }

    @Override
    @Transactional
    public void deleteUrl(String shortCode, User user) {
        Optional<Url> urlOpt = urlRepository.findByShortCode(shortCode);
        if (urlOpt.isPresent()) {
            Url url = urlOpt.get();
            if (!url.getUser().getId().equals(user.getId())) {
               throw new RuntimeException("Unauthorized");
            }
            urlRepository.delete(url);
            redisTemplate.delete(CACHE_KEY_PREFIX + shortCode);
        }
    }

    private void cacheUrl(String shortCode, Url url) {
        redisTemplate.opsForValue().set(CACHE_KEY_PREFIX + shortCode, url, 24, TimeUnit.HOURS);
    }

    private UrlResponse mapToResponse(Url url) {
        UrlResponse response = new UrlResponse();
        response.setOriginalUrl(url.getOriginalUrl());
        response.setShortCode(url.getShortCode());
        response.setShortUrl(baseUrl + url.getShortCode());
        response.setExpiresAt(url.getExpiresAt());
        response.setClickCount(url.getClickCount());
        return response;
    }
}
