package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.CourseResponse;
import com.campusmarketplace.application.dto.CreateCourseRequest;
import com.campusmarketplace.application.dto.UpdateCourseRequest;
import com.campusmarketplace.application.service.CourseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
@DisplayName("CourseController Unit Tests")
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CourseService courseService;

    private CourseResponse testCourseResponse;
    private CreateCourseRequest createRequest;
    private UpdateCourseRequest updateRequest;

    @BeforeEach
    void setUp() {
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

        createRequest = CreateCourseRequest.builder()
                .courseCode("CSE114")
                .courseName("Introduction to Programming")
                .department("Computer Science")
                .build();

        updateRequest = UpdateCourseRequest.builder()
                .courseName("Advanced Programming")
                .department("Computer Science")
                .build();
    }

    @Test
    @DisplayName("GET /api/courses - Should return all courses")
    void testGetAllCourses() throws Exception {
        // Given
        List<CourseResponse> courses = Arrays.asList(testCourseResponse);
        when(courseService.getAllCourses()).thenReturn(courses);

        // When & Then
        mockMvc.perform(get("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].courseCode").value("CSE114"))
                .andExpect(jsonPath("$[0].courseName").value("Introduction to Programming"))
                .andExpect(jsonPath("$[0].department").value("Computer Science"));

        verify(courseService).getAllCourses();
    }

    @Test
    @DisplayName("GET /api/courses/{id} - Should return course by ID")
    void testGetCourseById() throws Exception {
        // Given
        when(courseService.getCourseById(1L)).thenReturn(testCourseResponse);

        // When & Then
        mockMvc.perform(get("/api/courses/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.courseCode").value("CSE114"))
                .andExpect(jsonPath("$.courseName").value("Introduction to Programming"))
                .andExpect(jsonPath("$.fullCourseName").value("CSE114 - Introduction to Programming"));

        verify(courseService).getCourseById(1L);
    }

    @Test
    @DisplayName("POST /api/courses - Should create course")
    void testCreateCourse() throws Exception {
        // Given
        when(courseService.createCourse(any(CreateCourseRequest.class)))
                .thenReturn(testCourseResponse);

        // When & Then
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.courseCode").value("CSE114"))
                .andExpect(jsonPath("$.courseName").value("Introduction to Programming"));

        verify(courseService).createCourse(any(CreateCourseRequest.class));
    }

    @Test
    @DisplayName("POST /api/courses - Should return 400 for invalid request")
    void testCreateCourseInvalidRequest() throws Exception {
        // Given
        CreateCourseRequest invalidRequest = CreateCourseRequest.builder()
                .courseCode("") // Empty code should fail validation
                .courseName("")
                .department("")
                .build();

        // When & Then
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(courseService, never()).createCourse(any());
    }

    @Test
    @DisplayName("POST /api/courses - Should return 400 for invalid course code format")
    void testCreateCourseInvalidCodeFormat() throws Exception {
        // Given
        CreateCourseRequest invalidRequest = CreateCourseRequest.builder()
                .courseCode("cse-114") // Invalid format (lowercase and hyphen)
                .courseName("Introduction to Programming")
                .department("Computer Science")
                .build();

        // When & Then
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(courseService, never()).createCourse(any());
    }

    @Test
    @DisplayName("PUT /api/courses/{id} - Should update course")
    void testUpdateCourse() throws Exception {
        // Given
        CourseResponse updatedResponse = CourseResponse.builder()
                .id(1L)
                .courseCode("CSE114")
                .courseName("Advanced Programming")
                .department("Computer Science")
                .build();

        when(courseService.updateCourse(anyLong(), any(UpdateCourseRequest.class)))
                .thenReturn(updatedResponse);

        // When & Then
        mockMvc.perform(put("/api/courses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Advanced Programming"));

        verify(courseService).updateCourse(eq(1L), any(UpdateCourseRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/courses/{id} - Should delete course")
    void testDeleteCourse() throws Exception {
        // Given
        doNothing().when(courseService).deleteCourse(1L);

        // When & Then
        mockMvc.perform(delete("/api/courses/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Course deleted successfully"));

        verify(courseService).deleteCourse(1L);
    }

    @Test
    @DisplayName("GET /api/courses/{id}/listings - Should return listings")
    void testGetListingsForCourse() throws Exception {
        // Given
        when(courseService.getListingsForCourse(1L)).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/courses/1/listings")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(1L))
                .andExpect(jsonPath("$.listings").isArray())
                .andExpect(jsonPath("$.message").value("Listings feature not yet implemented"));

        verify(courseService).getListingsForCourse(1L);
    }
}

