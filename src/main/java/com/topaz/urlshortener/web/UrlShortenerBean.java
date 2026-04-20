package com.topaz.urlshortener.web;

import com.topaz.urlshortener.domain.ShortenedUrl;
import com.topaz.urlshortener.service.UrlShortenerService;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;

@Named
@ViewScoped
public class UrlShortenerBean implements Serializable {

    @Inject
    private UrlShortenerService service;

    private String originalUrl;
    private String alias;
    private String shortenedUrl;

    public void shorten() {
        try {
            ShortenedUrl result = service.shorten(originalUrl, alias);

            String baseUrl = FacesContext.getCurrentInstance()
                    .getExternalContext().getRequestContextPath();
            shortenedUrl = baseUrl + "/api/" + result.getCode();

        } catch (IllegalArgumentException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            shortenedUrl = null;
        }
    }

    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public String getShortenedUrl() { return shortenedUrl; }
}
