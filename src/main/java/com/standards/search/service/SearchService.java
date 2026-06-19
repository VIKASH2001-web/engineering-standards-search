package com.standards.search.service;

import com.standards.search.dto.SearchRequest;
import com.standards.search.dto.SearchResponse;
import com.standards.search.dto.StandardDTO;
import com.standards.search.model.Standard;
import com.standards.search.repository.StandardRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private final StandardRepository standardRepository;

    public SearchService(StandardRepository standardRepository) {
        this.standardRepository = standardRepository;
    }

    /**
     * Main search method — applies filters, computes relevance scores,
     * sorts results, and returns paginated response.
     */
    public SearchResponse search(SearchRequest request) {
        long startTime = System.currentTimeMillis();

        Pageable pageable = buildPageable(request);

        Page<Standard> page = standardRepository.searchStandards(
            request.getKeyword(),
            request.getCategory(),
            request.getOrganization(),
            request.getStatus(),
            request.getFromDate(),
            request.getToDate(),
            pageable
        );

        List<StandardDTO> results = page.getContent().stream()
            .map(s -> {
                double score = computeRelevanceScore(s, request.getKeyword());
                s.setRelevanceScore(score);
                return toDTO(s);
            })
            .collect(Collectors.toList());

        // If sorting by relevance, re-sort after scoring
        if ("relevance".equalsIgnoreCase(request.getSortBy()) && request.getKeyword() != null) {
            results.sort(Comparator.comparingDouble(StandardDTO::getRelevanceScore).reversed());
        }

        long queryTimeMs = System.currentTimeMillis() - startTime;

        return SearchResponse.builder()
            .results(results)
            .totalResults(page.getTotalElements())
            .page(request.getPage())
            .totalPages(page.getTotalPages())
            .queryTimeMs(queryTimeMs)
            .build();
    }

    /**
     * TF-IDF inspired relevance scoring:
     * - Title match scores highest (weight 3.0)
     * - Keywords field match scores medium (weight 2.0)
     * - Description match scores lowest (weight 1.0)
     * - Recency bonus: newer standards score slightly higher
     */
    private double computeRelevanceScore(Standard standard, String keyword) {
        if (keyword == null || keyword.isBlank()) return 1.0;

        String kw = keyword.toLowerCase();
        double score = 0.0;

        if (standard.getTitle() != null && standard.getTitle().toLowerCase().contains(kw)) {
            score += 3.0;
            // Bonus if keyword appears at the start of title
            if (standard.getTitle().toLowerCase().startsWith(kw)) score += 1.0;
        }
        if (standard.getKeywords() != null && standard.getKeywords().toLowerCase().contains(kw)) {
            score += 2.0;
        }
        if (standard.getDescription() != null && standard.getDescription().toLowerCase().contains(kw)) {
            // Count occurrences for frequency boost
            long occurrences = countOccurrences(standard.getDescription().toLowerCase(), kw);
            score += 1.0 + Math.min(occurrences * 0.2, 1.0); // cap frequency bonus at 1.0
        }

        // Recency bonus (0 to 0.5): newer = higher
        if (standard.getPublishedDate() != null) {
            int year = standard.getPublishedDate().getYear();
            int currentYear = java.time.LocalDate.now().getYear();
            double recencyBonus = Math.max(0, (year - 2000)) / (double)(currentYear - 2000) * 0.5;
            score += recencyBonus;
        }

        return score;
    }

    private long countOccurrences(String text, String keyword) {
        long count = 0;
        int index = 0;
        while ((index = text.indexOf(keyword, index)) != -1) {
            count++;
            index += keyword.length();
        }
        return count;
    }

    private Pageable buildPageable(SearchRequest request) {
        Sort sort;
        switch (request.getSortBy().toLowerCase()) {
            case "date":
                sort = Sort.by(Sort.Direction.DESC, "publishedDate");
                break;
            case "title":
                sort = Sort.by(Sort.Direction.ASC, "title");
                break;
            default:
                // For relevance sorting, fetch by date first, re-sort in memory after scoring
                sort = Sort.by(Sort.Direction.DESC, "publishedDate");
        }
        return PageRequest.of(request.getPage(), request.getSize(), sort);
    }

    private StandardDTO toDTO(Standard s) {
        return StandardDTO.builder()
            .id(s.getId())
            .title(s.getTitle())
            .category(s.getCategory())
            .description(s.getDescription())
            .standardCode(s.getStandardCode())
            .publishedDate(s.getPublishedDate())
            .organization(s.getOrganization())
            .status(s.getStatus())
            .relevanceScore(s.getRelevanceScore())
            .build();
    }

    public List<String> getCategories() {
        return standardRepository.findAllCategories();
    }

    public List<String> getOrganizations() {
        return standardRepository.findAllOrganizations();
    }
}
