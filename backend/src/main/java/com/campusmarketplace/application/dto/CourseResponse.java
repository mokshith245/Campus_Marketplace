package com.campusmarketplace.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for Course
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {
    private Long id;
    private String courseCode;
    private String courseName;
    private String department;
    private String fullCourseName; // courseCode - courseName
    private Boolean isActive;
    private Long listingsCount; // Will be populated when listings are implemented
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

