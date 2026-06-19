package com.standards.search.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class SearchRequest {
    private String keyword;       // full-text search across title, description, keywords
    private String category;      // filter by category
    private String organization;  // filter by org (ISO, ASTM, IEEE...)
    private String status;        // ACTIVE, WITHDRAWN, SUPERSEDED
    private LocalDate fromDate;   // published after
    private LocalDate toDate;     // published before
    private int page = 0;
    private int size = 10;
    private String sortBy = "relevance"; // relevance | date | title
}
