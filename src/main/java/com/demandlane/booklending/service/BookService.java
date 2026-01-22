package com.demandlane.booklending.service;

import com.demandlane.booklending.mapper.BookMapper;
import com.demandlane.booklending.model.dto.BookDto;
import com.demandlane.booklending.model.entity.Book;
import com.demandlane.booklending.model.response.BookResponse;
import com.demandlane.booklending.exception.BusinessException;
import com.demandlane.booklending.exception.ResourceNotFoundException;
import com.demandlane.booklending.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {
    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    
    @Transactional(readOnly = true)
    public Page<BookResponse> getAllBooks(Pageable pageable) {
        log.info("Fetching all books with pagination - page: {}, size: {}", 
                 pageable.getPageNumber(), pageable.getPageSize());
        return bookRepository.findAll(pageable)
                .map(bookMapper::toResponse);
    }
    
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        log.info("Fetching book with id: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return bookMapper.toResponse(book);
    }
    
    @Transactional(readOnly = true)
    public List<BookResponse> getAvailableBooks() {
        log.info("Fetching all available books");
        return bookRepository.findByAvailableCopiesGreaterThan(0).stream()
                .map(bookMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public BookResponse createBook(BookDto bookDto) {
        log.info("Creating new book: {}", bookDto.title());
        
        if (bookRepository.existsByIsbn(bookDto.isbn())) {
            throw new BusinessException("Book with ISBN " + bookDto.isbn() + " already exists");
        }
        
        if (bookDto.availableCopies() > bookDto.totalCopies()) {
            throw new BusinessException("Available copies cannot exceed total copies");
        }
        
        Book book = bookMapper.toEntity(bookDto);
        Book savedBook = bookRepository.save(book);
        log.info("Book created successfully with id: {}", savedBook.getId());
        return bookMapper.toResponse(savedBook);
    }
    
    @Transactional
    public BookResponse updateBook(Long id, BookDto bookDto) {
        log.info("Updating book with id: {}", id);
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        
        if (!existingBook.getIsbn().equals(bookDto.isbn()) && 
            bookRepository.existsByIsbn(bookDto.isbn())) {
            throw new BusinessException("Book with ISBN " + bookDto.isbn() + " already exists");
        }
        
        if (bookDto.availableCopies() > bookDto.totalCopies()) {
            throw new BusinessException("Available copies cannot exceed total copies");
        }
        
        existingBook.setTitle(bookDto.title());
        existingBook.setAuthor(bookDto.author());
        existingBook.setIsbn(bookDto.isbn());
        existingBook.setTotalCopies(bookDto.totalCopies());
        existingBook.setAvailableCopies(bookDto.availableCopies());
        
        Book updatedBook = bookRepository.save(existingBook);
        log.info("Book updated successfully with id: {}", updatedBook.getId());
        return bookMapper.toResponse(updatedBook);
    }
    
    @Transactional
    public void deleteBook(Long id) {
        log.info("Deleting book with id: {}", id);
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
        log.info("Book deleted successfully with id: {}", id);
    }
    
    @Transactional
    public List<BookResponse> createBooksInBulk(List<BookDto> bookDtos) {
        log.info("Creating {} books in bulk", bookDtos.size());
        
        List<Book> books = bookDtos.stream()
                .map(bookMapper::toEntity)
                .collect(Collectors.toList());
        
        List<Book> savedBooks = bookRepository.saveAll(books);
        log.info("Successfully created {} books in bulk", savedBooks.size());
        
        return savedBooks.stream()
                .map(bookMapper::toResponse)
                .collect(Collectors.toList());
    }
}
