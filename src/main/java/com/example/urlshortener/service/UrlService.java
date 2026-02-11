package com.example.urlshortener.service;

import com.example.urlshortener.dto.CreateUrlRequest;
import com.example.urlshortener.dto.UrlResponse;
import com.example.urlshortener.model.Url;
import com.example.urlshortener.model.User;

import java.util.Optional;

public interface UrlService {
    UrlResponse shortenUrl(CreateUrlRequest request, User user);
    Optional<Url> getOriginalUrl(String shortCode);
    void deleteUrl(String shortCode, User user);
}
