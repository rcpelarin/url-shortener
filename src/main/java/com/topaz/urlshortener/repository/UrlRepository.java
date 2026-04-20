package com.topaz.urlshortener.repository;

import com.topaz.urlshortener.domain.ShortenedUrl;

import javax.enterprise.context.ApplicationScoped;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Optional;

@ApplicationScoped
public class UrlRepository {

    @PersistenceContext
    private EntityManager em;

    public void save(ShortenedUrl url) {
        em.persist(url);
    }

    public void update(ShortenedUrl url) {
        em.merge(url);
    }

    public Optional<ShortenedUrl> findByCode(String code) {
        return em.createQuery("SELECT u FROM ShortenedUrl u WHERE u.code = :code", ShortenedUrl.class)
                .setParameter("code", code)
                .getResultList()
                .stream()
                .findFirst();
    }

    public boolean existsByCode(String code) {
        Long count = em.createQuery("SELECT COUNT(u) FROM ShortenedUrl u WHERE u.code = :code", Long.class)
                .setParameter("code", code)
                .getSingleResult();
        return count > 0;
    }
}
