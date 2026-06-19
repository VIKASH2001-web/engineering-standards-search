package com.standards.search.service;

import com.standards.search.dto.StandardDTO;
import com.standards.search.model.Standard;
import com.standards.search.repository.StandardRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StandardService {

    private final StandardRepository standardRepository;

    public StandardService(StandardRepository standardRepository) {
        this.standardRepository = standardRepository;
    }

    public StandardDTO create(Standard standard) {
        standard.setStatus(standard.getStatus() != null ? standard.getStatus() : "ACTIVE");
        Standard saved = standardRepository.save(standard);
        return toDTO(saved);
    }

    public StandardDTO getById(Long id) {
        Standard s = standardRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Standard not found with id: " + id));
        return toDTO(s);
    }

    public StandardDTO update(Long id, Standard updated) {
        Standard existing = standardRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Standard not found with id: " + id));
        existing.setTitle(updated.getTitle());
        existing.setCategory(updated.getCategory());
        existing.setDescription(updated.getDescription());
        existing.setKeywords(updated.getKeywords());
        existing.setOrganization(updated.getOrganization());
        existing.setPublishedDate(updated.getPublishedDate());
        existing.setStatus(updated.getStatus());
        return toDTO(standardRepository.save(existing));
    }

    public void delete(Long id) {
        if (!standardRepository.existsById(id)) {
            throw new RuntimeException("Standard not found with id: " + id);
        }
        standardRepository.deleteById(id);
    }

    public Map<String, Long> getStatusStats() {
        return standardRepository.countByStatus().stream()
            .collect(Collectors.toMap(
                row -> (String) row[0],
                row -> (Long) row[1]
            ));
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
            .build();
    }
}
