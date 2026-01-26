package com.newsaggregator.controller;

import com.newsaggregator.model.Source;
import com.newsaggregator.repository.SourceRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sources")
@RequiredArgsConstructor
@Tag(name = "Sources", description = "News Sources Management")
public class SourceController {

    private final SourceRepository sourceRepository;

    @GetMapping
    @Operation(summary = "Get All Sources")
    public List<Source> getAllSources() {
        return sourceRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Source by ID")
    public Source getSource(@PathVariable Long id) {
        return sourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Source not found"));
    }
}
