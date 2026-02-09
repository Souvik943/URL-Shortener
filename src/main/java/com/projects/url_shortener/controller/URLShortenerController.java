package com.projects.url_shortener.controller;

import com.projects.url_shortener.model.URLShortenerResponse;
import com.projects.url_shortener.model.URLShortenerRequest;
import com.projects.url_shortener.service.URLShortenerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class URLShortenerController {

    @Autowired
    private URLShortenerService urlShortenerService;

    @PostMapping(value = "/shorten")
    public ResponseEntity<URLShortenerResponse> shortenURL(@RequestBody URLShortenerRequest request) {
        return urlShortenerService.shortenURL(request);
    }

    @GetMapping(value = "/getOriginalURL")
    public ResponseEntity<URLShortenerResponse> getOriginalURL(@RequestBody URLShortenerRequest request) {
        return urlShortenerService.getOriginalURL(request);
    }
}
