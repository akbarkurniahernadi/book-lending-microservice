package com.demandlane.booklending.model.response;

import io.soabase.recordbuilder.core.RecordBuilder;

@RecordBuilder
public record BookResponse(
    Long id,
    String title,
    String author,
    String isbn,
    Integer totalCopies,
    Integer availableCopies
) {}
