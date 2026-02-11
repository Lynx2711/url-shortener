package com.example.urlshortener.service;

import com.example.urlshortener.dto.CreateUrlRequest;
import com.example.urlshortener.dto.UrlResponse;
import com.example.urlshortener.model.Url;
import com.example.urlshortener.model.User;
import com.example.urlshortener.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceImplTest {

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private Base62Service base62Service;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    
    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private UrlServiceImpl urlService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(urlService, "baseUrl", "http://localhost:8080/");
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void shortenUrl_ShouldGenerateShortCode() {
        User user = new User();
        user.setId(1L);

        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://google.com");

        Url savedUrl = new Url();
        savedUrl.setId(100L);
        savedUrl.setOriginalUrl("https://google.com");
        
        when(urlRepository.save(any(Url.class))).thenReturn(savedUrl);
        when(base62Service.encode(100L)).thenReturn("1C");

        UrlResponse response = urlService.shortenUrl(request, user);

        assertNotNull(response);
        assertEquals("1C", response.getShortCode());
        assertEquals("http://localhost:8080/1C", response.getShortUrl());
        verify(urlRepository, times(2)).save(any(Url.class)); // save initial, save with shortcode
    }

    @Test
    void getOriginalUrl_ShouldReturnFromCache() {
        String shortCode = "abc";
        Url cachedUrl = new Url();
        cachedUrl.setOriginalUrl("https://cached.com");

        when(valueOperations.get("url:" + shortCode)).thenReturn(cachedUrl);

        Optional<Url> result = urlService.getOriginalUrl(shortCode);

        assertTrue(result.isPresent());
        assertEquals("https://cached.com", result.get().getOriginalUrl());
        verify(urlRepository, never()).findByShortCode(anyString());
    }
}
