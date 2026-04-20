package com.topaz.urlshortener.rest;

import com.topaz.urlshortener.domain.ShortenedUrl;
import com.topaz.urlshortener.service.UrlShortenerService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.Response;
import java.net.URI;

@Path("/{code}")
public class RedirectResource {

    @Inject
    private UrlShortenerService service;

    @GET
    public Response redirect(@PathParam("code") String code) {
        return service.findByCode(code)
                .map(url -> Response.status(Response.Status.FOUND)
                        .location(URI.create(url.getOriginalUrl()))
                        .build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}
