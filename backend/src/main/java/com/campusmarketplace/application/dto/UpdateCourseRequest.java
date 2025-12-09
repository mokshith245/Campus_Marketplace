package com.campusmarketplace.application.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating a course
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCourseRequest {

    @Size(min = 2, max = 20, message = "Course code must be between 2 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Course code must contain only uppercase letters and numbers (e.g., CSE114, MATH131)")
    private String courseCode;

    @Size(min = 2, max = 255, message = "Course name must be between 2 and 255 characters")
    private String courseName;

    @Size(min = 2, max = 100, message = "Department must be between 2 and 100 characters")
    private String department;

    private Boolean isActive;
}

