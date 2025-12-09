package com.campusmarketplace.presentation.controller;

import com.campusmarketplace.application.dto.PageResponse;
import com.campusmarketplace.application.dto.UpdateUserRequest;
import com.campusmarketplace.application.dto.UserResponse;
import com.campusmarketplace.application.service.UserService;
import com.campusmarketplace.domain.entity.UserRole;
import com.campusmarketplace.domain.entity.UserStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@DisplayName("UserController Unit Tests")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserResponse userResponse;
    private PageResponse<UserResponse> pageResponse;

    @BeforeEach
    void setUp() {
        userResponse = UserResponse.builder()
                .userId(1L)
                .email("test@test.edu")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        List<UserResponse> users = Arrays.asList(userResponse);
        pageResponse = PageResponse.<UserResponse>builder()
                .content(users)
                .pageNumber(0)
                .pageSize(20)
                .totalElements(1L)
                .totalPages(1)
                .last(true)
                .first(true)
                .build();
    }

    @Test
    @DisplayName("GET /users - Should return all users")
    void testGetAllUsers() throws Exception {
        // Given
        when(userService.getAllUsers(any(), any(), any(), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(get("/users")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].userId").value(1L));

        verify(userService).getAllUsers(any(), any(), any(), anyInt(), anyInt(), anyString(), anyString());
    }

    @Test
    @DisplayName("GET /users/{id} - Should return user by ID")
    void testGetUserById() throws Exception {
        // Given
        when(userService.getUserById(1L)).thenReturn(userResponse);

        // When & Then
        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1L))
                .andExpect(jsonPath("$.email").value("test@test.edu"));

        verify(userService).getUserById(1L);
    }

    @Test
    @DisplayName("PUT /users/{id} - Should update user")
    void testUpdateUser() throws Exception {
        // Given
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Updated")
                .build();
        when(userService.updateUser(eq(1L), any(UpdateUserRequest.class))).thenReturn(userResponse);

        // When & Then
        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1L));

        verify(userService).updateUser(eq(1L), any(UpdateUserRequest.class));
    }

    @Test
    @DisplayName("DELETE /users/{id} - Should delete user")
    void testDeleteUser() throws Exception {
        // Given
        doNothing().when(userService).deleteUser(1L);

        // When & Then
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted successfully"));

        verify(userService).deleteUser(1L);
    }

    @Test
    @DisplayName("POST /users/{id}/suspend - Should suspend user")
    void testSuspendUser() throws Exception {
        // Given
        doNothing().when(userService).suspendUser(1L, null);

        // When & Then
        mockMvc.perform(post("/users/1/suspend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User suspended successfully"));

        verify(userService).suspendUser(1L, null);
    }

    @Test
    @DisplayName("POST /users/{id}/activate - Should activate user")
    void testActivateUser() throws Exception {
        // Given
        doNothing().when(userService).activateUser(1L);

        // When & Then
        mockMvc.perform(post("/users/1/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User activated successfully"));

        verify(userService).activateUser(1L);
    }

    @Test
    @DisplayName("GET /users/pending-approval - Should get pending users")
    void testGetPendingUsers() throws Exception {
        // Given
        when(userService.getPendingUsers(0, 20)).thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(get("/users/pending-approval"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        verify(userService).getPendingUsers(0, 20);
    }

    @Test
    @DisplayName("POST /users/{id}/approve - Should approve user")
    void testApproveUser() throws Exception {
        // Given
        doNothing().when(userService).approveUser(1L);

        // When & Then
        mockMvc.perform(post("/users/1/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User approved successfully"));

        verify(userService).approveUser(1L);
    }
}

