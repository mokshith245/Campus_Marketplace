package com.campusmarketplace.application.service;

import com.campusmarketplace.application.dto.CourseResponse;
import com.campusmarketplace.application.dto.CreateCourseRequest;
import com.campusmarketplace.application.dto.UpdateCourseRequest;
import com.campusmarketplace.application.mapper.CourseMapper;
import com.campusmarketplace.domain.entity.Course;
import com.campusmarketplace.domain.entity.User;
import com.campusmarketplace.domain.entity.UserRole;
import com.campusmarketplace.domain.repository.CourseRepository;
import com.campusmarketplace.infrastructure.security.SecurityContextHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CourseService Unit Tests")
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private SecurityContextHelper securityContextHelper;

    @InjectMocks
    private CourseService courseService;

    private Course testCourse;
    private CourseResponse testCourseResponse;
    private User adminUser;

    @BeforeEach
    void setUp() {
        testCourse = Course.builder()
                .id(1L)
                .courseCode("CSE114")
                .courseName("Introduction to Programming")
                .department("Computer Science")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testCourseResponse = CourseResponse.builder()
                .id(1L)
                .courseCode("CSE114")
                .courseName("Introduction to Programming")
                .department("Computer Science")
                .fullCourseName("CSE114 - Introduction to Programming")
                .isActive(true)
                .listingsCount(0L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        adminUser = User.builder()
                .id(1L)
                .email("admin@test.edu")
                .role(UserRole.ADMIN)
                .build();
    }

    @Test
    @DisplayName("Should get all active courses")
    void testGetAllCourses() {
        // Given
        List<Course> courses = Arrays.asList(testCourse);
        List<CourseResponse> expectedResponses = Arrays.asList(testCourseResponse);

        when(courseRepository.findAllActive()).thenReturn(courses);
        when(courseMapper.toCourseResponseList(courses)).thenReturn(expectedResponses);

        // When
        List<CourseResponse> result = courseService.getAllCourses();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CSE114", result.get(0).getCourseCode());
        verify(courseRepository).findAllActive();
        verify(courseMapper).toCourseResponseList(courses);
    }

    @Test
    @DisplayName("Should get course by ID")
    void testGetCourseById() {
        // Given
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));
        when(courseMapper.toCourseResponse(testCourse)).thenReturn(testCourseResponse);

        // When
        CourseResponse result = courseService.getCourseById(1L);

        // Then
        assertNotNull(result);
        assertEquals("CSE114", result.getCourseCode());
        assertEquals("Introduction to Programming", result.getCourseName());
        assertEquals(1L, result.getId());
        verify(courseRepository).findById(1L);
        verify(courseMapper).toCourseResponse(testCourse);
    }

    @Test
    @DisplayName("Should throw exception when course not found")
    void testGetCourseByIdNotFound() {
        // Given
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            courseService.getCourseById(999L);
        });

        assertEquals("Course not found with id: 999", exception.getMessage());
        verify(courseRepository).findById(999L);
    }

    @Test
    @DisplayName("Should create course successfully")
    void testCreateCourse() {
        // Given
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("MATH131")
                .courseName("Calculus I")
                .department("Mathematics")
                .build();

        Course savedCourse = Course.builder()
                .id(2L)
                .courseCode("MATH131")
                .courseName("Calculus I")
                .department("Mathematics")
                .isActive(true)
                .build();

        CourseResponse expectedResponse = CourseResponse.builder()
                .id(2L)
                .courseCode("MATH131")
                .courseName("Calculus I")
                .department("Mathematics")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(courseRepository.existsByCourseCode("MATH131")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(savedCourse);
        when(courseMapper.toCourseResponse(any(Course.class))).thenReturn(expectedResponse);

        // When
        CourseResponse result = courseService.createCourse(request);

        // Then
        assertNotNull(result);
        assertEquals("MATH131", result.getCourseCode());
        assertEquals("Calculus I", result.getCourseName());
        verify(securityContextHelper).requireAdmin();
        verify(courseRepository).existsByCourseCode("MATH131");
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    @DisplayName("Should normalize course code to uppercase")
    void testCreateCourseNormalizeCode() {
        // Given
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("cse114") // lowercase
                .courseName("Introduction to Programming")
                .department("Computer Science")
                .build();

        Course savedCourse = Course.builder()
                .id(1L)
                .courseCode("CSE114") // should be uppercase
                .courseName("Introduction to Programming")
                .department("Computer Science")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(courseRepository.existsByCourseCode("CSE114")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(savedCourse);
        when(courseMapper.toCourseResponse(any(Course.class))).thenReturn(testCourseResponse);

        // When
        courseService.createCourse(request);

        // Then
        verify(courseRepository).existsByCourseCode("CSE114"); // Verify uppercase check
        verify(courseRepository).save(argThat(course -> 
            course.getCourseCode().equals("CSE114")));
    }

    @Test
    @DisplayName("Should throw exception when creating course with duplicate code")
    void testCreateCourseDuplicateCode() {
        // Given
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("CSE114")
                .courseName("Introduction to Programming")
                .department("Computer Science")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(courseRepository.existsByCourseCode("CSE114")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            courseService.createCourse(request);
        });

        assertEquals("Course with code 'CSE114' already exists", exception.getMessage());
        verify(securityContextHelper).requireAdmin();
        verify(courseRepository).existsByCourseCode("CSE114");
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    @DisplayName("Should update course successfully")
    void testUpdateCourse() {
        // Given
        UpdateCourseRequest request = UpdateCourseRequest.builder()
                .courseName("Advanced Programming")
                .department("Computer Science")
                .build();

        Course updatedCourse = Course.builder()
                .id(1L)
                .courseCode("CSE114")
                .courseName("Advanced Programming")
                .department("Computer Science")
                .isActive(true)
                .build();

        CourseResponse expectedResponse = CourseResponse.builder()
                .id(1L)
                .courseCode("CSE114")
                .courseName("Advanced Programming")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(updatedCourse);
        when(courseMapper.toCourseResponse(any(Course.class))).thenReturn(expectedResponse);

        // When
        CourseResponse result = courseService.updateCourse(1L, request);

        // Then
        assertNotNull(result);
        assertEquals("Advanced Programming", result.getCourseName());
        verify(securityContextHelper).requireAdmin();
        verify(courseRepository).findById(1L);
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent course")
    void testUpdateCourseNotFound() {
        // Given
        UpdateCourseRequest request = UpdateCourseRequest.builder()
                .courseName("Updated")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            courseService.updateCourse(999L, request);
        });

        assertEquals("Course not found with id: 999", exception.getMessage());
        verify(securityContextHelper).requireAdmin();
        verify(courseRepository).findById(999L);
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    @DisplayName("Should prevent duplicate course code on update")
    void testUpdateCourseDuplicateCode() {
        // Given
        UpdateCourseRequest request = UpdateCourseRequest.builder()
                .courseCode("MATH131") // Different code that already exists
                .build();

        Course existingCourse = Course.builder()
                .id(2L)
                .courseCode("MATH131")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));
        when(courseRepository.existsByCourseCode("MATH131")).thenReturn(true);
        when(courseRepository.findById(2L)).thenReturn(Optional.of(existingCourse));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            courseService.updateCourse(1L, request);
        });

        assertEquals("Course with code 'MATH131' already exists", exception.getMessage());
        verify(securityContextHelper).requireAdmin();
        verify(courseRepository).findById(1L);
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    @DisplayName("Should soft delete course")
    void testDeleteCourse() {
        // Given
        doNothing().when(securityContextHelper).requireAdmin();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // When
        courseService.deleteCourse(1L);

        // Then
        assertFalse(testCourse.getIsActive());
        verify(securityContextHelper).requireAdmin();
        verify(courseRepository).findById(1L);
        verify(courseRepository).save(testCourse);
    }

    @Test
    @DisplayName("Should get listings for course (placeholder)")
    void testGetListingsForCourse() {
        // Given
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));

        // When
        List<Object> result = courseService.getListingsForCourse(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(courseRepository).findById(1L);
    }

    @Test
    @DisplayName("Should trim whitespace from course fields")
    void testCreateCourseTrimWhitespace() {
        // Given
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("  CSE114  ")
                .courseName("  Introduction to Programming  ")
                .department("  Computer Science  ")
                .build();

        Course savedCourse = Course.builder()
                .id(1L)
                .courseCode("CSE114")
                .courseName("Introduction to Programming")
                .department("Computer Science")
                .build();

        doNothing().when(securityContextHelper).requireAdmin();
        when(courseRepository.existsByCourseCode("CSE114")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(savedCourse);
        when(courseMapper.toCourseResponse(any(Course.class))).thenReturn(testCourseResponse);

        // When
        courseService.createCourse(request);

        // Then
        verify(courseRepository).save(argThat(course -> 
            course.getCourseCode().equals("CSE114") &&
            course.getCourseName().equals("Introduction to Programming") &&
            course.getDepartment().equals("Computer Science")));
    }
}

