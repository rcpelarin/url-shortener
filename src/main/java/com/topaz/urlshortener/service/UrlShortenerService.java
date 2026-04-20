package com.topaz.urlshortener.service;

import com.topaz.urlshortener.domain.ShortenedUrl;
import com.topaz.urlshortener.repository.UrlRepository;
import com.topaz.urlshortener.util.Base62;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import java.util.Optional;

@ApplicationScoped
public class UrlShortenerService {

    @Inject
    private UrlRepository repository;

    UrlShortenerService() {}

    UrlShortenerService(UrlRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public synchronized ShortenedUrl shorten(String originalUrl, String alias) {
        validateUrl(originalUrl);

        if (alias != null && !alias.trim().isEmpty()) {
            return shortenWithAlias(originalUrl, alias.trim());
        }
        return shortenWithGeneratedCode(originalUrl);
    }

    public Optional<ShortenedUrl> findByCode(String code) {
        return repository.findByCode(code);
    }

    private ShortenedUrl shortenWithAlias(String originalUrl, String alias) {
        if (!alias.matches("^[a-zA-Z0-9_-]+$")) {
            throw new IllegalArgumentException("Alias deve conter apenas letras, números, _ ou -");
        }
        if (alias.length() > 20) {
            throw new IllegalArgumentException("Alias deve ter no máximo 20 caracteres");
        }
        if (repository.existsByCode(alias)) {
            throw new IllegalArgumentException("Alias já está em uso: " + alias);
        }

        ShortenedUrl url = new ShortenedUrl(alias, originalUrl);
        repository.save(url);
        return url;
    }

    private ShortenedUrl shortenWithGeneratedCode(String originalUrl) {
        ShortenedUrl url = new ShortenedUrl("temp", originalUrl);
        repository.save(url);

        String code = Base62.encode(url.getId());
        url.setCode(code);
        repository.update(url);
        return url;
    }

    private void validateUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL não pode ser vazia");
        }
        if (!url.matches("^https?://.*")) {
            throw new IllegalArgumentException("URL deve começar com http:// ou https://");
        }
    }
}
