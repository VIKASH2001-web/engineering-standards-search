package com.standards.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StandardDTO {
    private Long id;
    private String title;
    private String category;
    private String description;
    private String standardCode;
    private LocalDate publishedDate;
    private String organization;
    private String status;
    private double relevanceScore;
}
