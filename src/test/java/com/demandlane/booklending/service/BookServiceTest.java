package com.demandlane.booklending.service;

import com.demandlane.booklending.mapper.BookMapper;
import com.demandlane.booklending.model.dto.BookDto;
import com.demandlane.booklending.model.entity.Book;
import com.demandlane.booklending.model.response.BookResponse;
import com.demandlane.booklending.exception.BusinessException;
import com.demandlane.booklending.exception.ResourceNotFoundException;
import com.demandlane.booklending.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookService bookService;

    private Book testBook;
    private BookResponse testBookResponse;
    private BookDto testBookDto;

    @BeforeEach
    void setUp() {
        testBook = Book.builder()
                .id(1L)
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn("978-0132350884")
                .totalCopies(5)
                .availableCopies(5)
                .build();
                
        testBookResponse = new BookResponse(1L, "Clean Code", "Robert C. Martin", 
                "978-0132350884", 5, 5);
                
        testBookDto = new BookDto(1L, "Clean Code", "Robert C. Martin", 
                "978-0132350884", 5, 5);
    }

    @Test
    void getAllBooks_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> bookPage = new PageImpl<>(Arrays.asList(testBook));
        
        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(bookMapper.toResponse(any(Book.class))).thenReturn(testBookResponse);

        Page<BookResponse> result = bookService.getAllBooks(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Clean Code", result.getContent().get(0).title());
        verify(bookRepository).findAll(pageable);
    }

    @Test
    void getBookById_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(bookMapper.toResponse(testBook)).thenReturn(testBookResponse);

        BookResponse result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Clean Code", result.title());
        verify(bookRepository).findById(1L);
    }

    @Test
    void getBookById_NotFound() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBookById(999L));
    }

    @Test
    void getAvailableBooks_Success() {
        List<Book> books = Arrays.asList(testBook);
        when(bookRepository.findByAvailableCopiesGreaterThan(0)).thenReturn(books);
        when(bookMapper.toResponse(any(Book.class))).thenReturn(testBookResponse);

        List<BookResponse> result = bookService.getAvailableBooks();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).availableCopies() > 0);
        verify(bookRepository).findByAvailableCopiesGreaterThan(0);
    }

    @Test
    void getAvailableBooks_EmptyList() {
        when(bookRepository.findByAvailableCopiesGreaterThan(0)).thenReturn(Arrays.asList());

        List<BookResponse> result = bookService.getAvailableBooks();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(bookRepository).findByAvailableCopiesGreaterThan(0);
    }

    @Test
    void createBook_Success() {
        BookDto newBookDto = new BookDto(null, "Design Patterns", "Gang of Four",
                "978-0201633610", 3, 3);
        Book savedBook = Book.builder()
                .id(2L)
                .title("Design Patterns")
                .author("Gang of Four")
                .isbn("978-0201633610")
                .totalCopies(3)
                .availableCopies(3)
                .build();
        BookResponse savedResponse = new BookResponse(2L, "Design Patterns", "Gang of Four",
                "978-0201633610", 3, 3);

        when(bookRepository.existsByIsbn("978-0201633610")).thenReturn(false);
        when(bookMapper.toEntity(newBookDto)).thenReturn(savedBook);
        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);
        when(bookMapper.toResponse(savedBook)).thenReturn(savedResponse);

        BookResponse result = bookService.createBook(newBookDto);

        assertNotNull(result);
        assertEquals(2L, result.id());
        assertEquals("Design Patterns", result.title());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void createBook_IsbnAlreadyExists() {
        BookDto newBookDto = new BookDto(null, "Design Patterns", "Gang of Four",
                "978-0132350884", 3, 3);

        when(bookRepository.existsByIsbn("978-0132350884")).thenReturn(true);

        assertThrows(BusinessException.class, () -> bookService.createBook(newBookDto));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void createBook_AvailableCopiesExceedsTotalCopies() {
        BookDto newBookDto = new BookDto(null, "Design Patterns", "Gang of Four",
                "978-0201633610", 3, 5);

        when(bookRepository.existsByIsbn("978-0201633610")).thenReturn(false);

        assertThrows(BusinessException.class, () -> bookService.createBook(newBookDto));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void updateBook_Success() {
        BookDto updateDto = new BookDto(1L, "Clean Code Updated", "Robert C. Martin",
                "978-0132350884", 10, 10);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);
        when(bookMapper.toResponse(any(Book.class))).thenReturn(testBookResponse);

        BookResponse result = bookService.updateBook(1L, updateDto);

        assertNotNull(result);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void updateBook_NotFound() {
        BookDto updateDto = new BookDto(999L, "Clean Code Updated", "Robert C. Martin",
                "978-0132350884", 10, 10);

        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.updateBook(999L, updateDto));
    }

    @Test
    void updateBook_AvailableCopiesExceedsTotalCopies() {
        BookDto updateDto = new BookDto(1L, "Clean Code Updated", "Robert C. Martin",
                "978-0132350884", 5, 10);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        assertThrows(BusinessException.class, () -> bookService.updateBook(1L, updateDto));
    }

    @Test
    void deleteBook_Success() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        doNothing().when(bookRepository).deleteById(1L);

        bookService.deleteBook(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void deleteBook_NotFound() {
        when(bookRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> bookService.deleteBook(999L));
        verify(bookRepository, never()).deleteById(999L);
    }
}
