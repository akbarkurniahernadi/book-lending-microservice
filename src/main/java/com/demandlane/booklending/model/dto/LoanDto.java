package com.demandlane.booklending.model.dto;

import io.soabase.recordbuilder.core.RecordBuilder;

import java.time.LocalDateTime;

@RecordBuilder
public record LoanDto(
    Long id,
    Long bookId,
    Long memberId,
    LocalDateTime borrowedAt,
    LocalDateTime dueDate,
    LocalDateTime returnedAt
) {}
