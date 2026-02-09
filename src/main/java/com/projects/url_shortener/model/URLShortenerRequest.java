package com.projects.url_shortener.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class URLShortenerRequest {
    private String shortCode;
    private String originalURL;
}
