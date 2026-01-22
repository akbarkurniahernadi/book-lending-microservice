package com.demandlane.booklending.model.response;

import io.soabase.recordbuilder.core.RecordBuilder;

import java.time.LocalDateTime;

@RecordBuilder
public record LoanResponse(
    Long id,
    Long bookId,
    Long memberId,
    LocalDateTime borrowedAt,
    LocalDateTime dueDate,
    LocalDateTime returnedAt
) {}
