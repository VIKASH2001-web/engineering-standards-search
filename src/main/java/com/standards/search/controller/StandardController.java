package com.standards.search.controller;

import com.standards.search.dto.StandardDTO;
import com.standards.search.model.Standard;
import com.standards.search.service.StandardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/standards")
@CrossOrigin(origins = "*")
public class StandardController {

    private final StandardService standardService;

    public StandardController(StandardService standardService) {
        this.standardService = standardService;
    }

    @PostMapping
    public ResponseEntity<StandardDTO> create(@Valid @RequestBody Standard standard) {
        return ResponseEntity.status(HttpStatus.CREATED).body(standardService.create(standard));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StandardDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(standardService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StandardDTO> update(@PathVariable Long id, @Valid @RequestBody Standard standard) {
        return ResponseEntity.ok(standardService.update(id, standard));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        standardService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        return ResponseEntity.ok(standardService.getStatusStats());
    }
}
