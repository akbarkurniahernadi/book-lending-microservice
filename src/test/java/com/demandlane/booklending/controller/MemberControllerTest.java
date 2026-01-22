package com.demandlane.booklending.controller;

import com.demandlane.booklending.model.dto.MemberDto;
import com.demandlane.booklending.model.response.MemberResponse;
import com.demandlane.booklending.exception.ResourceNotFoundException;
import com.demandlane.booklending.service.MemberService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MemberController.class)
@AutoConfigureMockMvc(addFilters = false)
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MemberService memberService;

    @Test
    void getAllMembers_Success() throws Exception {
        List<MemberResponse> members = Arrays.asList(
                new MemberResponse(1L, "John Doe", "john@example.com", 1L, "john_doe"),
                new MemberResponse(2L, "Jane Smith", "jane@example.com", 2L, "jane_smith")
        );
        Page<MemberResponse> memberPage = new PageImpl<>(members, PageRequest.of(0, 10), members.size());

        when(memberService.getAllMembers(any())).thenReturn(memberPage);

        mockMvc.perform(get("/api/v1/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("John Doe"))
                .andExpect(jsonPath("$.content[1].name").value("Jane Smith"));
    }

    @Test
    void getMemberById_Success() throws Exception {
        MemberResponse member = new MemberResponse(1L, "John Doe", "john@example.com", 1L, "john_doe");

        when(memberService.getMemberById(1L)).thenReturn(member);

        mockMvc.perform(get("/api/v1/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void getMemberById_NotFound() throws Exception {
        when(memberService.getMemberById(999L))
                .thenThrow(new ResourceNotFoundException("Member not found"));

        mockMvc.perform(get("/api/v1/members/999"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void createMember_Success() throws Exception {
        MemberDto request = new MemberDto(null, "John Doe", "john@example.com", "john_doe", "password123", null);
        MemberResponse response = new MemberResponse(1L, "John Doe", "john@example.com", 1L, "john_doe");

        when(memberService.createMember(any(MemberDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    void updateMember_Success() throws Exception {
        MemberDto request = new MemberDto(1L, "John Updated", "john.updated@example.com", "john_doe", "password123", null);
        MemberResponse response = new MemberResponse(1L, "John Updated", "john.updated@example.com", 1L, "john_doe");

        when(memberService.updateMember(eq(1L), any(MemberDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/members/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"));
    }

    @Test
    void deleteMember_Success() throws Exception {
        doNothing().when(memberService).deleteMember(1L);

        mockMvc.perform(delete("/api/v1/members/1"))
                .andExpect(status().isNoContent());

        verify(memberService, times(1)).deleteMember(1L);
    }
}
