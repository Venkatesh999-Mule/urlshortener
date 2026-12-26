package com.example.urlshortener.service;

import com.example.urlshortener.entity.Url;
import com.example.urlshortener.repository.UrlRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UrlService {

    private final UrlRepository repository;

    public UrlService(UrlRepository repository) {
        this.repository = repository;
    }

    public String shorten(String input) {

        String originalUrl = validateUrl(input);
        String urlHash = sha256(originalUrl);

        Optional<Url> existing = repository.findByUrlHash(urlHash);

        if (existing.isPresent()) {
            if (!existing.get().getOriginalUrl().equals(originalUrl)) {
                throw new IllegalStateException("URL hash collision");
            }
            return existing.get().getShortCode();
        }

        for (int attempt = 0; attempt < 20; attempt++) {

            String shortCode;

            if (attempt == 0) {
                shortCode = urlHash.substring(0, 7);
            } else {
                shortCode = sha256(originalUrl + "#" + attempt)
                        .substring(0, 7);
            }

            try {
                Url url = new Url(originalUrl, urlHash, shortCode);
                Url savedUrl = repository.saveAndFlush(url);

                return savedUrl.getShortCode();

            } catch (DataIntegrityViolationException ex) {

                Optional<Url> duplicate =
                        repository.findByUrlHash(urlHash);

                if (duplicate.isPresent()) {
                    if (!duplicate.get().getOriginalUrl()
                            .equals(originalUrl)) {
                        throw new IllegalStateException(
                                "URL hash collision"
                        );
                    }
                    return duplicate.get().getShortCode();
                }

                if (repository.findByShortCode(shortCode).isEmpty()) {
                    throw ex;
                }
            }
        }

        throw new IllegalStateException(
                "Unable to generate a short code"
        );
    }

    private String validateUrl(String input) {

        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("URL is required");
        }

        String value = input.trim();

        if (value.length() > 2048) {
            throw new IllegalArgumentException("URL is too long");
        }

        try {
            URI uri = URI.create(value);

            boolean validScheme =
                    "http".equalsIgnoreCase(uri.getScheme())
                            || "https".equalsIgnoreCase(uri.getScheme());

            if (!validScheme || uri.getHost() == null) {
                throw new IllegalArgumentException();
            }

            return value;

        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Enter a valid HTTP or HTTPS URL"
            );
        }
    }

    private String sha256(String value) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable", ex
            );
        }
    }
    @Transactional
    public String redirect(String shortCode) {

        Url url = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short code not found"
                ));

        repository.incrementClickCount(shortCode);

        return url.getOriginalUrl();
    }
    public Url getStats(String shortCode) {

        return repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short code not found"
                ));
    }
    @Transactional
    public void deleteUrl(String shortCode) {

        Url url = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short code not found"
                ));

        repository.delete(url);
    }

}