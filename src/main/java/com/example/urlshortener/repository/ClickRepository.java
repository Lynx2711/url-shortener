package com.example.urlshortener.repository;

import com.example.urlshortener.model.Click;
import com.example.urlshortener.model.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ClickRepository extends JpaRepository<Click, Long> {
    List<Click> findByUrl(Url url);
    long countByUrl(Url url);

    @Query("SELECT c.country, COUNT(c) FROM Click c WHERE c.url = :url GROUP BY c.country")
    List<Object[]> countClicksByCountry(@Param("url") Url url);

    @Query("SELECT c.userAgent, COUNT(c) FROM Click c WHERE c.url = :url GROUP BY c.userAgent")
    List<Object[]> countClicksByUserAgent(@Param("url") Url url);
    
    @Query("SELECT CAST(c.clickedAt AS LocalDate), COUNT(c) FROM Click c WHERE c.url = :url AND c.clickedAt >= :startDate GROUP BY CAST(c.clickedAt AS LocalDate)")
    List<Object[]> countClicksByDate(@Param("url") Url url, @Param("startDate") LocalDateTime startDate);
}
