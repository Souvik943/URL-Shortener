package com.projects.url_shortener.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class URLShortenerResponse {
    private String responseDescription;
}
