package com.standards.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {
    private List<StandardDTO> results;
    private long totalResults;
    private int page;
    private int totalPages;
    private long queryTimeMs;
}
