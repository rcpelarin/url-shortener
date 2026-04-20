package com.topaz.urlshortener.rest;

import com.topaz.urlshortener.domain.ShortenedUrl;
import com.topaz.urlshortener.service.UrlShortenerService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/urls")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UrlResource {

    @Inject
    private UrlShortenerService service;

    @POST
    public Response shorten(Map<String, String> request) {
        try {
            String originalUrl = request.get("url");
            String alias = request.get("alias");

            ShortenedUrl shortened = service.shorten(originalUrl, alias);

            Map<String, String> response = new HashMap<>();
            response.put("code", shortened.getCode());
            response.put("originalUrl", shortened.getOriginalUrl());

            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }
    }
}
