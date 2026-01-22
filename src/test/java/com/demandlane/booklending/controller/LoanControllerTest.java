package com.demandlane.booklending.controller;

import com.demandlane.booklending.model.request.BorrowRequest;
import com.demandlane.booklending.model.response.LoanResponse;
import com.demandlane.booklending.service.LoanService;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoanController.class)
@AutoConfigureMockMvc(addFilters = false)
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LoanService loanService;

    @Test
    void borrowBook_Success() throws Exception {
        BorrowRequest request = new BorrowRequest(1L, 1L);
        LoanResponse response = new LoanResponse(1L, 1L, 1L,
                LocalDateTime.now(), LocalDateTime.now().plusDays(14), null);

        when(loanService.borrowBook(any(BorrowRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.memberId").value(1));
    }

    @Test
    void returnBook_Success() throws Exception {
        LoanResponse response = new LoanResponse(1L, 1L, 1L,
                LocalDateTime.now().minusDays(7), LocalDateTime.now().plusDays(7), LocalDateTime.now());

        when(loanService.returnBook(1L)).thenReturn(response);

        mockMvc.perform(put("/api/v1/loans/1/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedAt").exists());
    }

    @Test
    void getAllLoans_Success() throws Exception {
        List<LoanResponse> loans = Arrays.asList(
                new LoanResponse(1L, 1L, 1L,
                        LocalDateTime.now(), LocalDateTime.now().plusDays(14), null),
                new LoanResponse(2L, 2L, 2L,
                        LocalDateTime.now(), LocalDateTime.now().plusDays(14), null)
        );
        Page<LoanResponse> loanPage = new PageImpl<>(loans, PageRequest.of(0, 10), loans.size());

        when(loanService.getAllLoans(any())).thenReturn(loanPage);

        mockMvc.perform(get("/api/v1/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void getLoanById_Success() throws Exception {
        LoanResponse loan = new LoanResponse(1L, 1L, 1L,
                LocalDateTime.now(), LocalDateTime.now().plusDays(14), null);

        when(loanService.getLoanById(1L)).thenReturn(loan);

        mockMvc.perform(get("/api/v1/loans/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.bookId").value(1));
    }

    @Test
    void getActiveLoansByMember_Success() throws Exception {
        List<LoanResponse> loans = Arrays.asList(
                new LoanResponse(1L, 1L, 1L,
                        LocalDateTime.now(), LocalDateTime.now().plusDays(14), null)
        );

        when(loanService.getActiveLoansByMember(1L)).thenReturn(loans);

        mockMvc.perform(get("/api/v1/loans/member/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].returnedAt").doesNotExist());
    }
}
