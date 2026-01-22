package com.demandlane.booklending.model.response;

import io.soabase.recordbuilder.core.RecordBuilder;

@RecordBuilder
public record LoginResponse(
    String token,
    String username,
    String role
) {}
