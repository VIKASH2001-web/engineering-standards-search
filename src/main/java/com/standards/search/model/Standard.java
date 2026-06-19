package com.standards.search.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "standards", indexes = {
    @Index(name = "idx_category", columnList = "category"),
    @Index(name = "idx_published_date", columnList = "publishedDate")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Standard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Category is required")
    @Column(nullable = false)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String keywords;

    @NotBlank(message = "Standard code is required")
    @Column(nullable = false, unique = true)
    private String standardCode;  // e.g. "ISO-9001", "ASTM-A36"

    @NotNull(message = "Published date is required")
    @Column(nullable = false)
    private LocalDate publishedDate;

    private String organization;  // e.g. "ISO", "ASTM", "IEEE"

    private String status;  // ACTIVE, WITHDRAWN, SUPERSEDED

    // Relevance score computed at query time (not persisted)
    @Transient
    private double relevanceScore;
}
