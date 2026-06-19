package com.standards.search;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.standards.search.dto.SearchRequest;
import com.standards.search.model.Standard;
import com.standards.search.repository.StandardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SearchControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StandardRepository standardRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        standardRepository.deleteAll();
        standardRepository.save(Standard.builder()
            .title("Structural Steel Standard")
            .category("Materials")
            .description("Standard for structural steel in construction")
            .keywords("steel, structural, construction")
            .standardCode("ASTM-A36")
            .publishedDate(LocalDate.of(2020, 1, 1))
            .organization("ASTM")
            .status("ACTIVE")
            .build());
        standardRepository.save(Standard.builder()
            .title("Electrical Safety Standard")
            .category("Electrical")
            .description("Safety requirements for electrical installations")
            .keywords("electrical, safety, wiring")
            .standardCode("IEC-60364")
            .publishedDate(LocalDate.of(2019, 6, 15))
            .organization("IEC")
            .status("ACTIVE")
            .build());
    }

    @Test
    void GET_search_withKeyword_returns200() throws Exception {
        mockMvc.perform(get("/api/search?keyword=steel"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalResults").value(1))
            .andExpect(jsonPath("$.results[0].title").value("Structural Steel Standard"));
    }

    @Test
    void GET_search_withCategory_filtersCorrectly() throws Exception {
        mockMvc.perform(get("/api/search?category=Electrical"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalResults").value(1))
            .andExpect(jsonPath("$.results[0].standardCode").value("IEC-60364"));
    }

    @Test
    void POST_search_withFilters_returns200() throws Exception {
        SearchRequest request = new SearchRequest();
        request.setKeyword("safety");
        request.setStatus("ACTIVE");

        mockMvc.perform(post("/api/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.results").isArray())
            .andExpect(jsonPath("$.queryTimeMs").isNumber());
    }

    @Test
    void GET_filters_returnsCategories() throws Exception {
        mockMvc.perform(get("/api/search/filters"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.categories").isArray())
            .andExpect(jsonPath("$.organizations").isArray());
    }

    @Test
    void POST_createStandard_thenSearch_returnsIt() throws Exception {
        Standard newStandard = Standard.builder()
            .title("Fire Safety Standard")
            .category("Safety")
            .description("Requirements for fire prevention in buildings")
            .keywords("fire, safety, prevention, sprinkler")
            .standardCode("NFPA-101")
            .publishedDate(LocalDate.of(2021, 3, 10))
            .organization("NFPA")
            .status("ACTIVE")
            .build();

        mockMvc.perform(post("/api/standards")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newStandard)))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/search?keyword=fire"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalResults").value(1))
            .andExpect(jsonPath("$.results[0].standardCode").value("NFPA-101"));
    }
}
