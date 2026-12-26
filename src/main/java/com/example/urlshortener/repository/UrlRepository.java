package com.example.urlshortener.repository;

import com.example.urlshortener.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface UrlRepository extends JpaRepository<Url, Long> {

    Optional<Url> findByUrlHash(String urlHash);

    Optional<Url> findByShortCode(String shortCode);
    @Modifying
    @Transactional
    @Query("""
       UPDATE Url u
       SET u.clickCount = u.clickCount + 1
       WHERE u.shortCode = :code
       """)
    int incrementClickCount(@Param("code") String code);
}
