package com.demandlane.booklending.model.response;

import io.soabase.recordbuilder.core.RecordBuilder;

@RecordBuilder
public record MemberResponse(
    Long id,
    String name,
    String email,
    Long userId,
    String username
) {}
