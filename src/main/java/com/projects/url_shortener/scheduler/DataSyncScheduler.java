package com.projects.url_shortener.scheduler;

import com.projects.url_shortener.model.entity.URLDetails;
import com.projects.url_shortener.repository.URLShortenerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Set;

@Component
public class DataSyncScheduler {

    @Autowired
    private URLShortenerRepository urlShortenerRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String URLS_TO_BE_SYNCED_QUEUE_KEY = "QUEUE_SYNC_KEY";

    @Scheduled(fixedDelay = 60000)
    public void syncToMasterDB() {
        Set<String> pendingShortCodes = redisTemplate.opsForSet().members(URLS_TO_BE_SYNCED_QUEUE_KEY);

        if (pendingShortCodes == null || pendingShortCodes.isEmpty()) {
            return;
        }

        for (String shortCode : pendingShortCodes) {
            try {
                processSingleUrl(shortCode);
            } catch (Exception e) {
                System.err.println("Failed to sync shortCode: " + shortCode + " - " + e.getMessage());
            }
        }
    }

    private void processSingleUrl(String shortCode) {
        String longUrl = redisTemplate.opsForValue().get(shortCode);

        if (longUrl == null) {
            System.out.println("Found expired/missing key in queue, cleaning up: " + shortCode);
            redisTemplate.opsForSet().remove(URLS_TO_BE_SYNCED_QUEUE_KEY, shortCode);
            return;
        }

        String timestamp = LocalDateTime.now().toString();

        URLDetails urlDetails = URLDetails.builder()
                .originalURL(longUrl)
                .shortCode(shortCode)
                .createdAt(timestamp)
                .build();

        urlShortenerRepository.save(urlDetails);
        redisTemplate.opsForSet().remove(URLS_TO_BE_SYNCED_QUEUE_KEY, shortCode);
    }
}