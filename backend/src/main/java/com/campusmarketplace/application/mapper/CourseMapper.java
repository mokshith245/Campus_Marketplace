package com.campusmarketplace.application.mapper;

import com.campusmarketplace.application.dto.CourseResponse;
import com.campusmarketplace.domain.entity.Course;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CourseMapper {

    /**
     * Convert Course entity to CourseResponse DTO
     */
    public CourseResponse toCourseResponse(Course course) {
        if (course == null) {
            return null;
        }

        return CourseResponse.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .courseName(course.getCourseName())
                .department(course.getDepartment())
                .fullCourseName(course.getFullCourseName())
                .isActive(course.getIsActive())
                .listingsCount(0L) // Will be populated when listings are implemented
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }

    /**
     * Convert list of courses to list of responses
     */
    public List<CourseResponse> toCourseResponseList(List<Course> courses) {
        if (courses == null) {
            return List.of();
        }
        return courses.stream()
                .map(this::toCourseResponse)
                .collect(Collectors.toList());
    }
}

