package com.standards.search;

import com.standards.search.dto.SearchRequest;
import com.standards.search.dto.SearchResponse;
import com.standards.search.model.Standard;
import com.standards.search.repository.StandardRepository;
import com.standards.search.service.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private StandardRepository standardRepository;

    @InjectMocks
    private SearchService searchService;

    private Standard sampleStandard;

    @BeforeEach
    void setUp() {
        sampleStandard = Standard.builder()
            .id(1L)
            .title("Structural Steel Standards")
            .category("Materials")
            .description("Standards for structural steel used in construction and engineering applications")
            .keywords("steel, structural, construction, tensile strength")
            .standardCode("ASTM-A36")
            .publishedDate(LocalDate.of(2020, 1, 15))
            .organization("ASTM")
            .status("ACTIVE")
            .build();
    }

    @Test
    void search_withKeyword_returnsMatchingResults() {
        when(standardRepository.searchStandards(
            anyString(), any(), any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(sampleStandard)));

        SearchRequest request = new SearchRequest();
        request.setKeyword("steel");

        SearchResponse response = searchService.search(request);

        assertThat(response.getTotalResults()).isEqualTo(1);
        assertThat(response.getResults()).hasSize(1);
        assertThat(response.getResults().get(0).getTitle()).contains("Steel");
    }

    @Test
    void search_withNoKeyword_returnsAllResults() {
        when(standardRepository.searchStandards(
            isNull(), any(), any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(sampleStandard)));

        SearchRequest request = new SearchRequest();

        SearchResponse response = searchService.search(request);

        assertThat(response.getTotalResults()).isEqualTo(1);
    }

    @Test
    void search_relevanceScore_titleMatchScoresHigher() {
        Standard titleMatch = Standard.builder()
            .id(1L).title("Steel Beams Standard").category("Materials")
            .description("Some other content").keywords("beams")
            .standardCode("ISO-001").publishedDate(LocalDate.of(2020, 1, 1))
            .organization("ISO").status("ACTIVE").build();

        Standard descriptionMatch = Standard.builder()
            .id(2L).title("Construction Methods").category("Methods")
            .description("This covers steel usage in construction")
            .keywords("construction").standardCode("ISO-002")
            .publishedDate(LocalDate.of(2020, 1, 1))
            .organization("ISO").status("ACTIVE").build();

        when(standardRepository.searchStandards(
            anyString(), any(), any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(descriptionMatch, titleMatch)));

        SearchRequest request = new SearchRequest();
        request.setKeyword("steel");
        request.setSortBy("relevance");

        SearchResponse response = searchService.search(request);

        // Title match should be ranked first
        assertThat(response.getResults().get(0).getTitle()).contains("Steel");
        assertThat(response.getResults().get(0).getRelevanceScore())
            .isGreaterThan(response.getResults().get(1).getRelevanceScore());
    }

    @Test
    void search_emptyResults_returnsEmptyResponse() {
        when(standardRepository.searchStandards(
            anyString(), any(), any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of()));

        SearchRequest request = new SearchRequest();
        request.setKeyword("nonexistent");

        SearchResponse response = searchService.search(request);

        assertThat(response.getTotalResults()).isEqualTo(0);
        assertThat(response.getResults()).isEmpty();
    }

    @Test
    void search_responseContainsQueryTime() {
        when(standardRepository.searchStandards(
            any(), any(), any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(sampleStandard)));

        SearchResponse response = searchService.search(new SearchRequest());

        assertThat(response.getQueryTimeMs()).isGreaterThanOrEqualTo(0);
    }
}
