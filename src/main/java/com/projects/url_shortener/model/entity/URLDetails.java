package com.projects.url_shortener.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "url_details")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class URLDetails {
    @Id
    private String shortCode;
    private String originalURL;
    private String createdAt;
}
