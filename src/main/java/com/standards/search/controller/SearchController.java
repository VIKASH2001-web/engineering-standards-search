package com.standards.search.controller;

import com.standards.search.dto.SearchRequest;
import com.standards.search.dto.SearchResponse;
import com.standards.search.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "*")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    /**
     * POST /api/search
     * Full search with filters, pagination, and relevance ranking.
     *
     * Request body example:
     * {
     *   "keyword": "structural steel",
     *   "category": "Materials",
     *   "organization": "ASTM",
     *   "status": "ACTIVE",
     *   "fromDate": "2015-01-01",
     *   "toDate": "2024-12-31",
     *   "page": 0,
     *   "size": 10,
     *   "sortBy": "relevance"
     * }
     */
    @PostMapping
    public ResponseEntity<SearchResponse> search(@RequestBody SearchRequest request) {
        SearchResponse response = searchService.search(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/search?keyword=steel&category=Materials&page=0&size=10
     * Convenience GET endpoint for simple keyword searches.
     */
    @GetMapping
    public ResponseEntity<SearchResponse> quickSearch(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String organization,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "relevance") String sortBy
    ) {
        SearchRequest request = new SearchRequest();
        request.setKeyword(keyword);
        request.setCategory(category);
        request.setOrganization(organization);
        request.setStatus(status);
        request.setPage(page);
        request.setSize(size);
        request.setSortBy(sortBy);

        return ResponseEntity.ok(searchService.search(request));
    }

    /**
     * GET /api/search/filters
     * Returns available filter options (categories, organizations).
     */
    @GetMapping("/filters")
    public ResponseEntity<Map<String, List<String>>> getFilters() {
        return ResponseEntity.ok(Map.of(
            "categories", searchService.getCategories(),
            "organizations", searchService.getOrganizations()
        ));
    }
}
