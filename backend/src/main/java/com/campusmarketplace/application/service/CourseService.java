package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CourseResponse;
import com.campusmarketplace.application.dto.CreateCourseRequest;
import com.campusmarketplace.application.dto.UpdateCourseRequest;
import com.campusmarketplace.application.mapper.CourseMapper;
import com.campusmarketplace.domain.entity.Course;
import com.campusmarketplace.domain.repository.CourseRepository;
import com.campusmarketplace.domain.repository.ListingRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {

    private final CourseRepository courseRepository;
    private final ListingRepository listingRepository;
    private final CourseMapper courseMapper;
    private final SecurityContextHelper securityContextHelper;

    /**
     * Get all active courses
     */
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        List<Course> courses = courseRepository.findAllActive();
        return courseMapper.toCourseResponseList(courses);
    }

    /**
     * Get course by ID
     */
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));
        
        return courseMapper.toCourseResponse(course);
    }

    /**
     * Create new course (Admin only)
     */
    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {
        securityContextHelper.requireAdmin();

        // Normalize course code to uppercase
        String courseCode = request.getCourseCode().toUpperCase().trim();

        // Check if course code already exists
        if (courseRepository.existsByCourseCode(courseCode)) {
            throw new RuntimeException("Course with code '" + courseCode + "' already exists");
        }

        Course course = Course.builder()
                .courseCode(courseCode)
                .courseName(request.getCourseName().trim())
                .department(request.getDepartment().trim())
                .isActive(true)
                .build();

        course = courseRepository.save(course);
        log.info("Course created: {} - {} (ID: {})", course.getCourseCode(), course.getCourseName(), course.getId());

        return courseMapper.toCourseResponse(course);
    }

    /**
     * Update course (Admin only)
     */
    @Transactional
    public CourseResponse updateCourse(Long id, UpdateCourseRequest request) {
        securityContextHelper.requireAdmin();

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        // Update fields if provided
        if (request.getCourseCode() != null) {
            String courseCode = request.getCourseCode().toUpperCase().trim();
            
            // Check if new course code already exists (and is different from current)
            if (!courseCode.equals(course.getCourseCode()) && courseRepository.existsByCourseCode(courseCode)) {
                throw new RuntimeException("Course with code '" + courseCode + "' already exists");
            }
            
            course.setCourseCode(courseCode);
        }
        if (request.getCourseName() != null) {
            course.setCourseName(request.getCourseName().trim());
        }
        if (request.getDepartment() != null) {
            course.setDepartment(request.getDepartment().trim());
        }
        if (request.getIsActive() != null) {
            course.setIsActive(request.getIsActive());
        }

        course = courseRepository.save(course);
        log.info("Course updated: {} - {} (ID: {})", course.getCourseCode(), course.getCourseName(), course.getId());

        return courseMapper.toCourseResponse(course);
    }

    /**
     * Delete course (Admin only) - Soft delete
     */
    @Transactional
    public void deleteCourse(Long id) {
        securityContextHelper.requireAdmin();

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        // Soft delete by setting isActive to false
        course.setIsActive(false);
        courseRepository.save(course);
        
        log.info("Course soft deleted: {} - {} (ID: {})", course.getCourseCode(), course.getCourseName(), course.getId());
    }

    /**
     * Get listings for a course
     */
    @Transactional(readOnly = true)
    public List<Object> getListingsForCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        // Return count for now - full listing details can be retrieved via /api/listings?courseId={id}
        long count = listingRepository.countByCourseIdAndStatus(id, com.campusmarketplace.domain.entity.Listing.ListingStatus.AVAILABLE);
        log.info("Found {} active listings for course: {} - {} (ID: {})", 
                count, course.getCourseCode(), course.getCourseName(), course.getId());
        
        return List.of(Map.of("courseId", id, "count", count, "message", "Use /api/listings?courseId=" + id + " to get listing details"));
    }
}

