package com.projects.url_shortener.repository;

import com.projects.url_shortener.model.entity.URLDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface URLShortenerRepository extends JpaRepository<URLDetails, Long> {
    Optional<URLDetails> findByShortCode(String shortCode);
}
