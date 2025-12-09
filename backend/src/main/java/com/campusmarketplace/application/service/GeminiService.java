package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.SearchCriteria;
import com.campusmarketplace.domain.entity.Listing;
import com.campusmarketplace.domain.repository.CategoryRepository;
import com.campusmarketplace.domain.repository.CourseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Google Gemini AI API integration
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiService {

    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.5-flash}")
    private String model;

    @Value("${gemini.max-tokens:1000}")
    private Integer maxTokens;

    /**
     * Parse natural language query into search criteria
     * Note: Caching disabled to ensure fresh Gemini AI responses for each query
     */
    public SearchCriteria parseSearchQuery(String naturalLanguageQuery) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("Gemini API key not configured, using fallback parsing");
            return parseSearchQueryFallback(naturalLanguageQuery);
        }

        try {
            // Get available categories and courses for context
            String categories = categoryRepository.findAllActive().stream()
                    .map(cat -> cat.getName() + " (id:" + cat.getId() + ")")
                    .collect(Collectors.joining(", "));

            String courses = courseRepository.findAllActive().stream()
                    .map(course -> course.getCourseCode() + " - " + course.getCourseName() + " (id:" + course.getId() + ")")
                    .limit(20)
                    .collect(Collectors.joining(", "));

            String systemPrompt = """
                    You are a helpful assistant that parses natural language search queries for a campus marketplace.
                    Extract search criteria from user queries and return ONLY a JSON object with the following structure:
                    {
                        "query": "main search keywords ONLY (remove filler words like 'do you have', 'looking for', 'I need', etc.)",
                        "categoryId": null or number,
                        "categoryName": null or string,
                        "courseId": null or number,
                        "courseCode": null or string (e.g., "CMPE202"),
                        "condition": null or one of: "NEW", "LIKE_NEW", "GOOD", "FAIR", "POOR",
                        "minPrice": null or number,
                        "maxPrice": null or number,
                        "keywords": ["array", "of", "keywords"],
                        "sortBy": "relevance" or "price" or "date",
                        "intent": "user intent description"
                    }
                    
                    IMPORTANT: The "query" field should contain ONLY the essential search keywords. 
                    Remove all conversational filler words like: "do you have", "looking for", "I need", "show me", "find me", "can you", "is there", etc.
                    Extract only the product/item name and relevant attributes.
                    
                    Available categories: %s
                    Available courses: %s
                    
                    Examples:
                    - "do you have a used textbook for cmpe202?" -> {"query": "textbook", "courseCode": "CMPE202", "condition": "GOOD", "keywords": ["textbook", "cmpe202", "used"]}
                    - "do you have calculus book?" -> {"query": "calculus book", "keywords": ["calculus", "book"]}
                    - "cheap calculus book in good condition" -> {"query": "calculus book", "condition": "GOOD", "keywords": ["calculus", "book", "cheap"], "sortBy": "price"}
                    - "looking for a laptop under $500" -> {"query": "laptop", "maxPrice": 500, "keywords": ["laptop"], "sortBy": "price"}
                    - "I need a like new iPhone for less than 800 bucks" -> {"query": "iPhone", "condition": "LIKE_NEW", "maxPrice": 800, "keywords": ["iPhone"]}
                    - "show me electronics" -> {"query": "electronics", "categoryName": "Electronics", "keywords": ["electronics"]}
                    
                    Return ONLY valid JSON, no additional text or markdown formatting.
                    """.formatted(categories, courses);

            String userPrompt = "Parse this search query: \"" + naturalLanguageQuery + "\"";
            String fullPrompt = systemPrompt + "\n\n" + userPrompt;

            // Call Gemini API
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", fullPrompt)
                ))
            ));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Parse Gemini response
                JsonNode responseJson = objectMapper.readTree(response.getBody());
                String generatedText = responseJson
                        .path("candidates").get(0)
                        .path("content")
                        .path("parts").get(0)
                        .path("text").asText();

                // Clean response (remove markdown code blocks if present)
                generatedText = generatedText.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();

                // Parse JSON response
                JsonNode jsonNode = objectMapper.readTree(generatedText);
                SearchCriteria criteria = parseJsonToSearchCriteria(jsonNode, naturalLanguageQuery);

                log.info("Parsed query '{}' to criteria: {}", naturalLanguageQuery, criteria);
                return criteria;
            } else {
                log.error("Gemini API returned non-OK status: {}", response.getStatusCode());
                return parseSearchQueryFallback(naturalLanguageQuery);
            }

        } catch (Exception e) {
            log.error("Error calling Gemini API: {}", e.getMessage(), e);
            return parseSearchQueryFallback(naturalLanguageQuery);
        }
    }

    /**
     * Parse JSON response to SearchCriteria
     */
    private SearchCriteria parseJsonToSearchCriteria(JsonNode json, String originalQuery) {
        SearchCriteria.SearchCriteriaBuilder builder = SearchCriteria.builder()
                .query(json.has("query") ? json.get("query").asText() : originalQuery)
                .keywords(parseKeywords(json))
                .sortBy(json.has("sortBy") ? json.get("sortBy").asText("relevance") : "relevance")
                .intent(json.has("intent") ? json.get("intent").asText() : "search");

        // Parse category
        if (json.has("categoryId") && !json.get("categoryId").isNull()) {
            builder.categoryId(json.get("categoryId").asLong());
        }
        if (json.has("categoryName") && !json.get("categoryName").isNull()) {
            builder.categoryName(json.get("categoryName").asText());
        }

        // Parse course
        if (json.has("courseId") && !json.get("courseId").isNull()) {
            builder.courseId(json.get("courseId").asLong());
        }
        if (json.has("courseCode") && !json.get("courseCode").isNull()) {
            String courseCode = json.get("courseCode").asText().toUpperCase();
            builder.courseCode(courseCode);
            courseRepository.findByCourseCode(courseCode).ifPresent(course -> {
                builder.courseId(course.getId());
            });
        }

        // Parse condition
        if (json.has("condition") && !json.get("condition").isNull()) {
            String conditionStr = json.get("condition").asText().toUpperCase();
            try {
                if (conditionStr.contains("USED")) {
                    builder.condition(Listing.ItemCondition.GOOD);
                } else if (conditionStr.contains("NEW")) {
                    builder.condition(Listing.ItemCondition.NEW);
                } else {
                    builder.condition(Listing.ItemCondition.valueOf(conditionStr));
                }
            } catch (IllegalArgumentException e) {
                log.warn("Invalid condition value: {}", conditionStr);
            }
        }

        // Parse price range
        if (json.has("minPrice") && !json.get("minPrice").isNull()) {
            builder.minPrice(new BigDecimal(json.get("minPrice").asDouble()));
        }
        if (json.has("maxPrice") && !json.get("maxPrice").isNull()) {
            builder.maxPrice(new BigDecimal(json.get("maxPrice").asDouble()));
        }

        return builder.build();
    }

    /**
     * Parse keywords array from JSON
     */
    private List<String> parseKeywords(JsonNode json) {
        List<String> keywords = new ArrayList<>();
        if (json.has("keywords") && json.get("keywords").isArray()) {
            for (JsonNode keyword : json.get("keywords")) {
                keywords.add(keyword.asText().toLowerCase());
            }
        }
        if (keywords.isEmpty() && json.has("query")) {
            String query = json.get("query").asText();
            keywords = Arrays.stream(query.split("\\s+"))
                    .filter(word -> word.length() > 2)
                    .map(String::toLowerCase)
                    .collect(Collectors.toList());
        }
        return keywords;
    }

    /**
     * Fallback parsing when Gemini is not available
     */
    private SearchCriteria parseSearchQueryFallback(String query) {
        log.info("Using fallback parsing for query: {}", query);
        String lowerQuery = query.toLowerCase();

        // Remove common filler words/phrases from the query
        String cleanedQuery = query
                .replaceAll("(?i)^(do you have|looking for|i need|i want|show me|find me|can you|is there|are there)\\s+", "")
                .replaceAll("(?i)\\s+(please|thanks|thank you)\\s*$", "")
                .trim();

        SearchCriteria.SearchCriteriaBuilder builder = SearchCriteria.builder()
                .query(cleanedQuery)
                .keywords(Arrays.stream(cleanedQuery.split("\\s+"))
                        .filter(word -> word.length() > 2)
                        .map(String::toLowerCase)
                        .collect(Collectors.toList()))
                .sortBy("relevance")
                .intent("search");

        // Try to extract course code
        String coursePattern = "([A-Z]{2,4}\\s*\\d{3})";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(coursePattern, 
                java.util.regex.Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher matcher = pattern.matcher(query);
        if (matcher.find()) {
            String courseCode = matcher.group(1).toUpperCase().replaceAll("\\s+", "");
            builder.courseCode(courseCode);
            courseRepository.findByCourseCode(courseCode).ifPresent(course -> {
                builder.courseId(course.getId());
            });
        }

        // Try to extract condition
        if (lowerQuery.contains("new") || lowerQuery.contains("brand new")) {
            builder.condition(Listing.ItemCondition.NEW);
        } else if (lowerQuery.contains("used") || lowerQuery.contains("second hand")) {
            builder.condition(Listing.ItemCondition.GOOD);
        } else if (lowerQuery.contains("good condition")) {
            builder.condition(Listing.ItemCondition.GOOD);
        } else if (lowerQuery.contains("like new")) {
            builder.condition(Listing.ItemCondition.LIKE_NEW);
        }

        // Try to extract price
        java.util.regex.Pattern pricePattern = java.util.regex.Pattern.compile(
                "(?:under|below|less than|max|maximum)\\s*\\$?(\\d+)", 
                java.util.regex.Pattern.CASE_INSENSITIVE);
        matcher = pricePattern.matcher(query);
        if (matcher.find()) {
            builder.maxPrice(new BigDecimal(matcher.group(1)));
            builder.sortBy("price");
        }

        pricePattern = java.util.regex.Pattern.compile(
                "(?:over|above|more than|min|minimum)\\s*\\$?(\\d+)", 
                java.util.regex.Pattern.CASE_INSENSITIVE);
        matcher = pricePattern.matcher(query);
        if (matcher.find()) {
            builder.minPrice(new BigDecimal(matcher.group(1)));
        }

        // Try to extract category keywords
        if (lowerQuery.contains("textbook") || lowerQuery.contains("book")) {
            categoryRepository.findAllActive().stream()
                    .filter(cat -> cat.getName().toLowerCase().contains("textbook") || 
                                 cat.getName().toLowerCase().contains("book"))
                    .findFirst()
                    .ifPresent(cat -> {
                        builder.categoryId(cat.getId());
                        builder.categoryName(cat.getName());
                    });
        }

        return builder.build();
    }

    /**
     * Check if Gemini is configured
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.trim().isEmpty();
    }
}

