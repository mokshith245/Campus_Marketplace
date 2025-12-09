package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.ListingResponse;
import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.SearchCriteria;
import com.campusmarketplace.application.dto.SearchRequest;
import com.campusmarketplace.application.mapper.ListingMapper;
import com.campusmarketplace.domain.entity.Listing;
import com.campusmarketplace.domain.entity.Listing.ItemCondition;
import com.campusmarketplace.domain.entity.Listing.ListingStatus;
import com.campusmarketplace.domain.repository.CategoryRepository;
import com.campusmarketplace.domain.repository.CourseRepository;
import com.campusmarketplace.domain.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final ListingRepository listingRepository;
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final ListingMapper listingMapper;
    private final GeminiService geminiService;

    /**
     * Advanced search with filters
     */
    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> search(SearchRequest request) {
        // Determine sort order
        Sort sort;
        if ("price".equalsIgnoreCase(request.getSortBy())) {
            sort = Sort.by("price").ascending();
        } else if ("date".equalsIgnoreCase(request.getSortBy())) {
            sort = Sort.by("createdAt").descending();
        } else {
            // Default: relevance (for full-text search) or date
            sort = Sort.by("createdAt").descending();
        }

        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);
        Page<Listing> listingPage;

        // Use full-text search if query is provided
        if (request.getQuery() != null && !request.getQuery().trim().isEmpty()) {
            // Try full-text search first
            Pageable unsortedPageable = PageRequest.of(request.getPage(), request.getSize(), Sort.unsorted());
            listingPage = listingRepository.searchByText(request.getQuery().trim(), unsortedPageable);
            
            // If no results from full-text search, fallback to ILIKE search with first meaningful keyword
            if (listingPage.isEmpty()) {
                log.info("Full-text search returned 0 results, trying ILIKE fallback for query: {}", request.getQuery());
                // Use the first meaningful word (longest word or first word if only short words)
                String[] words = request.getQuery().trim().split("\\s+");
                String searchTerm = Arrays.stream(words)
                        .filter(w -> w.length() > 2) // Skip short words like "a", "an", "the"
                        .max((a, b) -> Integer.compare(a.length(), b.length())) // Use longest word
                        .orElse(words.length > 0 ? words[0] : request.getQuery().trim());
                
                log.info("Using fallback search term: {}", searchTerm);
                listingPage = listingRepository.searchWithFilters(
                        request.getCategoryId(),
                        request.getCourseId(),
                        request.getMinPrice(),
                        request.getMaxPrice(),
                        request.getCondition() != null ? request.getCondition().name() : null,
                        ListingStatus.AVAILABLE.name(),
                        searchTerm,
                        unsortedPageable
                );
            }
        } else {
            // Use filtered search - ignore Pageable sort for native query
            listingPage = listingRepository.searchWithFilters(
                    request.getCategoryId(),
                    request.getCourseId(),
                    request.getMinPrice(),
                    request.getMaxPrice(),
                    request.getCondition() != null ? request.getCondition().name() : null,
                    ListingStatus.AVAILABLE.name(),
                    null,
                    PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.unsorted())
            );
        }

        List<ListingResponse> listings = listingPage.getContent().stream()
                .map(listingMapper::toListingResponse)
                .collect(Collectors.toList());

        return PageResponse.<ListingResponse>builder()
                .content(listings)
                .pageNumber(listingPage.getNumber())
                .pageSize(listingPage.getSize())
                .totalElements(listingPage.getTotalElements())
                .totalPages(listingPage.getTotalPages())
                .last(listingPage.isLast())
                .first(listingPage.isFirst())
                .build();
    }

    /**
     * Get auto-complete suggestions
     */
    @Transactional(readOnly = true)
    public List<String> getSuggestions(String query) {
        if (query == null || query.trim().isEmpty() || query.length() < 2) {
            return List.of();
        }

        // Simple implementation: return popular search terms
        // TODO: Implement actual auto-complete from search history or popular searches
        List<String> suggestions = new ArrayList<>();
        
        // For now, return category and course names that match
        String searchTerm = "%" + query.toLowerCase() + "%";
        
        // This is a placeholder - in production, you'd query a search history table
        suggestions.add(query + " textbook");
        suggestions.add(query + " book");
        suggestions.add(query + " course");
        
        return suggestions.stream().limit(10).collect(Collectors.toList());
    }

    /**
     * AI-powered natural language search (OpenAI integration)
     * Parses natural language queries and converts them to structured search criteria
     */
    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> smartSearch(String naturalLanguageQuery) {
        if (naturalLanguageQuery == null || naturalLanguageQuery.trim().isEmpty()) {
            log.warn("Empty query provided to smart search");
            return PageResponse.<ListingResponse>builder()
                    .content(List.of())
                    .pageNumber(0)
                    .pageSize(20)
                    .totalElements(0L)
                    .totalPages(0)
                    .last(true)
                    .first(true)
                    .build();
        }

        log.info("Smart search query: {}", naturalLanguageQuery);

        try {
            // Parse natural language query using Gemini
            SearchCriteria criteria = geminiService.parseSearchQuery(naturalLanguageQuery.trim());

            // Convert SearchCriteria to SearchRequest
            SearchRequest request = SearchRequest.builder()
                    .query(criteria.getQuery())
                    .categoryId(criteria.getCategoryId())
                    .courseId(criteria.getCourseId())
                    .minPrice(criteria.getMinPrice())
                    .maxPrice(criteria.getMaxPrice())
                    .condition(criteria.getCondition())
                    .sortBy(criteria.getSortBy() != null ? criteria.getSortBy() : "relevance")
                    .page(0)
                    .size(20)
                    .build();

            log.info("Parsed search criteria: query='{}', categoryId={}, courseId={}, condition={}, priceRange=[{}, {}]",
                    criteria.getQuery(), criteria.getCategoryId(), criteria.getCourseId(), criteria.getCondition(),
                    criteria.getMinPrice(), criteria.getMaxPrice());

            // Perform search with parsed criteria
            PageResponse<ListingResponse> results = search(request);

            // If strict search returns no results and we had a category filter, try again without it
            if (results.getTotalElements() == 0 && criteria.getCategoryId() != null) {
                log.info("Strict search returned 0 results, retrying without category filter");
                SearchRequest relaxedRequest = SearchRequest.builder()
                        .query(criteria.getQuery())
                        // Remove category filter
                        .categoryId(null)
                        .courseId(criteria.getCourseId())
                        .minPrice(criteria.getMinPrice())
                        .maxPrice(criteria.getMaxPrice())
                        .condition(criteria.getCondition())
                        .sortBy(criteria.getSortBy() != null ? criteria.getSortBy() : "relevance")
                        .page(0)
                        .size(20)
                        .build();
                
                return search(relaxedRequest);
            }

            return results;

        } catch (Exception e) {
            log.error("Error in smart search, falling back to basic search: {}", e.getMessage(), e);
            // Fallback to basic text search
            SearchRequest fallbackRequest = SearchRequest.builder()
                    .query(naturalLanguageQuery)
                    .page(0)
                    .size(20)
                    .sortBy("relevance")
                    .build();
            return search(fallbackRequest);
        }
    }

    /**
     * Get available filter options
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getFilterOptions() {
        // Get all active categories
        List<Object> categories = categoryRepository.findAllActive().stream()
                .map(cat -> Map.of("id", cat.getId(), "name", cat.getName(), "slug", cat.getSlug()))
                .collect(Collectors.toList());

        // Get all active courses
        List<Object> courses = courseRepository.findAllActive().stream()
                .map(course -> Map.of("id", course.getId(), "code", course.getCourseCode(), "name", course.getCourseName()))
                .collect(Collectors.toList());

        // Get condition options
        List<String> conditions = List.of("NEW", "LIKE_NEW", "GOOD", "FAIR", "POOR");

        // Get price ranges (could be calculated from actual listings)
        Map<String, BigDecimal> priceRanges = Map.of(
                "min", BigDecimal.ZERO,
                "max", new BigDecimal("10000")
        );

        return Map.of(
                "categories", categories,
                "courses", courses,
                "conditions", conditions,
                "priceRanges", priceRanges
        );
    }
}

