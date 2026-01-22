package com.demandlane.booklending.controller;

import com.demandlane.booklending.model.dto.BookDto;
import com.demandlane.booklending.model.response.BookResponse;
import com.demandlane.booklending.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class BookControllerTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private BookService bookService;
    
    @Test
    @WithMockUser(roles = "MEMBER")
    void getAllBooks_Success() throws Exception {
        List<BookResponse> books = Arrays.asList(
                new BookResponse(1L, "Book 1", "Author 1", "ISBN1", 5, 5),
                new BookResponse(2L, "Book 2", "Author 2", "ISBN2", 3, 3)
        );
        Page<BookResponse> bookPage = new PageImpl<>(books, PageRequest.of(0, 10), books.size());
        
        when(bookService.getAllBooks(any())).thenReturn(bookPage);
        
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Book 1"));
    }
    
    @Test
    @WithMockUser(roles = "MEMBER")
    void getAvailableBooks_Success() throws Exception {
        List<BookResponse> books = Arrays.asList(
                new BookResponse(1L, "Available Book 1", "Author 1", "ISBN1", 5, 3),
                new BookResponse(2L, "Available Book 2", "Author 2", "ISBN2", 3, 1)
        );
        
        when(bookService.getAvailableBooks()).thenReturn(books);
        
        mockMvc.perform(get("/api/v1/books/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Available Book 1"))
                .andExpect(jsonPath("$[0].availableCopies").value(3))
                .andExpect(jsonPath("$[1].availableCopies").value(1));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void createBook_Success() throws Exception {
        BookDto bookDto = new BookDto(null, "New Book", "New Author", "ISBN123", 5, 5);
        BookResponse savedBook = new BookResponse(1L, "New Book", "New Author", "ISBN123", 5, 5);
        
        when(bookService.createBook(any(BookDto.class))).thenReturn(savedBook);
        
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Book"));
    }
    
    @Test
    @WithMockUser(roles = "MEMBER")
    void createBook_Forbidden() throws Exception {
        BookDto bookDto = new BookDto(null, "New Book", "New Author", "ISBN123", 5, 5);
        
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDto)))
                .andExpect(status().isForbidden());
    }
}
