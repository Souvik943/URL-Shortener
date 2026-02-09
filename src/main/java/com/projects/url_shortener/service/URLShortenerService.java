package com.projects.url_shortener.service;

import com.projects.url_shortener.model.URLShortenerResponse;
import com.projects.url_shortener.model.URLShortenerRequest;
import org.springframework.http.ResponseEntity;

public interface URLShortenerService {
    ResponseEntity<URLShortenerResponse> shortenURL(URLShortenerRequest request);
    ResponseEntity<URLShortenerResponse> getOriginalURL(URLShortenerRequest request);
}
