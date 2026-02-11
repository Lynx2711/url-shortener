package com.example.urlshortener.repository;

import com.example.urlshortener.model.Url;
import com.example.urlshortener.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long> {
    Optional<Url> findByShortCode(String shortCode);
    Page<Url> findByUser(User user, Pageable pageable);
    boolean existsByShortCode(String shortCode);
}
