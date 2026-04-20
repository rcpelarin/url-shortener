package com.topaz.urlshortener.service;

import com.topaz.urlshortener.domain.ShortenedUrl;
import com.topaz.urlshortener.repository.UrlRepository;
import com.topaz.urlshortener.service.UrlShortenerService;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class UrlShortenerServiceTest {

    private UrlShortenerService service;
    private UrlRepository repository;

    @Before
    public void setUp() {
        repository = mock(UrlRepository.class);
        service = new UrlShortenerService(repository);
    }

    @Test
    public void shouldShortenWithAlias() {
        when(repository.existsByCode("meu-link")).thenReturn(false);

        ShortenedUrl result = service.shorten("https://example.com", "meu-link");

        assertEquals("meu-link", result.getCode());
        assertEquals("https://example.com", result.getOriginalUrl());
        verify(repository).save(any(ShortenedUrl.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectDuplicateAlias() {
        when(repository.existsByCode("taken")).thenReturn(true);
        service.shorten("https://example.com", "taken");
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectInvalidAliasCharacters() {
        service.shorten("https://example.com", "meu link!");
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectAliasTooLong() {
        service.shorten("https://example.com", "aaaaaaaaaaaaaaaaaaaaa");
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectEmptyUrl() {
        service.shorten("", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectUrlWithoutProtocol() {
        service.shorten("example.com", null);
    }

    @Test
    public void shouldGenerateCodeWhenNoAlias() throws Exception {
        doAnswer(invocation -> {
            ShortenedUrl entity = invocation.getArgument(0);
            Field idField = ShortenedUrl.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, 1L);
            return null;
        }).when(repository).save(any(ShortenedUrl.class));

        ShortenedUrl result = service.shorten("https://example.com", null);

        verify(repository).save(any(ShortenedUrl.class));
        verify(repository).update(any(ShortenedUrl.class));
        assertEquals("https://example.com", result.getOriginalUrl());
        assertEquals("1", result.getCode());
    }
}
