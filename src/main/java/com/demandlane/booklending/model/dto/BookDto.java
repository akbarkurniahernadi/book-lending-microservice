package com.demandlane.booklending.model.dto;

import io.soabase.recordbuilder.core.RecordBuilder;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@RecordBuilder
public record BookDto(
    Long id,
    
    @NotBlank(message = "Title is required")
    String title,
    
    @NotBlank(message = "Author is required")
    String author,
    
    @NotBlank(message = "ISBN is required")
    String isbn,
    
    @NotNull(message = "Total copies is required")
    @Min(value = 0, message = "Total copies must be at least 0")
    Integer totalCopies,
    
    @NotNull(message = "Available copies is required")
    @Min(value = 0, message = "Available copies must be at least 0")
    Integer availableCopies
) {}
