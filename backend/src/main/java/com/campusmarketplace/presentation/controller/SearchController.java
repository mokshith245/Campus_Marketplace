package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.SearchRequest;
import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.application.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "APIs for searching listings")
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    @Operation(summary = "Advanced search", description = "Advanced search with filters")
    public ResponseEntity<PageResponse<ListingResponse>> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) java.math.BigDecimal minPrice,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false) com.campusmarketplace.domain.entity.Listing.ItemCondition condition,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .categoryId(categoryId)
                .courseId(courseId)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .condition(condition)
                .sortBy(sortBy)
                .page(page)
                .size(size)
                .build();

        PageResponse<ListingResponse> results = searchService.search(request);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get search suggestions", description = "Get auto-complete suggestions for search")
    public ResponseEntity<Map<String, Object>> getSuggestions(@RequestParam String query) {
        List<String> suggestions = searchService.getSuggestions(query);
        return ResponseEntity.ok(Map.of("suggestions", suggestions, "query", query));
    }

    @PostMapping("/smart")
    @Operation(summary = "AI-powered search", description = "Natural language search with AI parsing")
    public ResponseEntity<PageResponse<ListingResponse>> smartSearch(
            @RequestBody Map<String, String> request
    ) {
        String query = request.get("query");
        PageResponse<ListingResponse> results = searchService.smartSearch(query);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/filters")
    @Operation(summary = "Get filter options", description = "Get available filter options for search")
    public ResponseEntity<Map<String, Object>> getFilterOptions() {
        Map<String, Object> filters = searchService.getFilterOptions();
        return ResponseEntity.ok(filters);
    }
}

