package com.demandlane.booklending.model.request;

import io.soabase.recordbuilder.core.RecordBuilder;
import jakarta.validation.constraints.NotNull;

@RecordBuilder
public record BorrowRequest(
    @NotNull(message = "Book ID is required")
    Long bookId,
    
    @NotNull(message = "Member ID is required")
    Long memberId
) {}
