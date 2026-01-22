package com.demandlane.booklending.controller;

import com.demandlane.booklending.model.request.AdminRegisterRequest;
import com.demandlane.booklending.model.response.LoginResponse;
import com.demandlane.booklending.service.AdminService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private AdminService adminService;
    
    @Test
    void registerAdmin_WithValidSecretKey_Success() throws Exception {
        // Arrange
        AdminRegisterRequest request = new AdminRegisterRequest("admin", "admin123");
        LoginResponse response = new LoginResponse("jwt-token", "admin", "ADMIN");
        
        when(adminService.registerAdmin(any(AdminRegisterRequest.class), anyString()))
                .thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/admin/register")
                        .header("X-Admin-Secret", "test-secret-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.token").value("jwt-token"));
    }
    
    @Test
    void registerAdmin_WithInvalidSecretKey_Unauthorized() throws Exception {
        // Arrange
        AdminRegisterRequest request = new AdminRegisterRequest("admin", "admin123");
        
        when(adminService.registerAdmin(any(AdminRegisterRequest.class), anyString()))
                .thenThrow(new SecurityException("Invalid admin secret key"));
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/admin/register")
                        .header("X-Admin-Secret", "wrong-secret-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }
}
