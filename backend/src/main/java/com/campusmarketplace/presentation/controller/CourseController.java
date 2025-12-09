package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.CourseResponse;
import com.campusmarketplace.application.dto.CreateCourseRequest;
import com.campusmarketplace.application.dto.UpdateCourseRequest;
import com.campusmarketplace.application.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
@Tag(name = "Course Management", description = "APIs for managing university courses")
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    @Operation(summary = "Get all courses", description = "Get all active courses ordered by department and course code")
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        List<CourseResponse> courses = courseService.getAllCourses();
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course by ID", description = "Get course details by ID")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        CourseResponse course = courseService.getCourseById(id);
        return ResponseEntity.ok(course);
    }

    @PostMapping
    @Operation(summary = "Create new course", description = "Create a new course (Admin only)")
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CreateCourseRequest request
    ) {
        CourseResponse course = courseService.createCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(course);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update course", description = "Update course details (Admin only)")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCourseRequest request
    ) {
        CourseResponse course = courseService.updateCourse(id, request);
        return ResponseEntity.ok(course);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete course", description = "Soft delete course (Admin only)")
    public ResponseEntity<Map<String, String>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(Map.of("message", "Course deleted successfully"));
    }

    @GetMapping("/{id}/listings")
    @Operation(summary = "Get listings for course", description = "Get all listings for a specific course (Not yet implemented)")
    public ResponseEntity<Map<String, Object>> getListingsForCourse(@PathVariable Long id) {
        List<Object> listings = courseService.getListingsForCourse(id);
        return ResponseEntity.ok(Map.of(
            "courseId", id,
            "listings", listings,
            "message", "Listings feature not yet implemented"
        ));
    }
}

