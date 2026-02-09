package com.projects.url_shortener.service.impl;

import com.projects.url_shortener.model.URLShortenerResponse;
import com.projects.url_shortener.model.entity.URLDetails;
import com.projects.url_shortener.model.URLShortenerRequest;
import com.projects.url_shortener.repository.URLShortenerRepository;
import com.projects.url_shortener.service.URLShortenerService;
import com.projects.url_shortener.util.URLShortenerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class URLShortenerServiceImpl implements URLShortenerService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private URLShortenerRepository urlShortenerRepository;

    private static final Long initialOffset = 10_000_000_000L;
    private static final String URLS_TO_BE_SYNCED_QUEUE_KEY = "QUEUE_SYNC_KEY";

    @Override
    public ResponseEntity<URLShortenerResponse> shortenURL(URLShortenerRequest request) {
        try {
            Long id = redisTemplate.opsForValue().increment("global_url_counter");
            long finalId = (id != null ? id : 0L) + initialOffset;

            String shortCode = URLShortenerUtil.encode(finalId);
            if (shortCode == null) {
                throw new RuntimeException("Encoding failed");
            }

            redisTemplate.opsForValue().set(shortCode, request.getOriginalURL(), 1, TimeUnit.DAYS);
            redisTemplate.opsForSet().add(URLS_TO_BE_SYNCED_QUEUE_KEY, shortCode);

            URLShortenerResponse response = URLShortenerResponse.builder()
                    .responseDescription("Short Code is generated : " + shortCode)
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(URLShortenerResponse.builder()
                            .responseDescription("System error: Could not process request at this time")
                            .build());
        }
    }

    @Override
    public ResponseEntity<URLShortenerResponse> getOriginalURL(URLShortenerRequest request) {
        String originalURlString;
        try {
            String originalURL = redisTemplate.opsForValue().get(request.getShortCode());
            if(originalURL != null) {
                URLShortenerResponse response = URLShortenerResponse.builder()
                        .responseDescription("Long URL found in cache : " + originalURL)
                        .build();

                return ResponseEntity.ok(response);
            }
            Optional<URLDetails> urlDetailsOptional = urlShortenerRepository.findByShortCode(request.getShortCode());
            if(urlDetailsOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(URLShortenerResponse.builder()
                                .responseDescription("Did not get any long URL for : " + request.getShortCode())
                                .build());
            }
            originalURlString = urlDetailsOptional.get().getOriginalURL();
            redisTemplate.opsForValue().set(request.getShortCode(), originalURlString, 1, TimeUnit.DAYS);
        } catch (Exception e) {
            System.out.println("Exception :" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(URLShortenerResponse.builder()
                            .responseDescription("System error: Could not process request at this time")
                            .build());
        }
        URLShortenerResponse response = URLShortenerResponse.builder()
                .responseDescription("Long URL found in DB : " + originalURlString)
                .build();

        return ResponseEntity.ok(response);
    }
}
