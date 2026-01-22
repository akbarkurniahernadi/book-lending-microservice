package com.demandlane.booklending.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "lending")
@Data
public class LendingConfig {
    private int maxActiveLoans;
    private int loanDurationDays;
    private boolean allowBorrowWithOverdue;
}
