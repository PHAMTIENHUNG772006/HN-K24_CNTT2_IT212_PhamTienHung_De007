package com.banking.exceptions;

import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class DailyLimitExceededException extends RuntimeException {
    private final LocalDate currentDate;
    private final BigDecimal configuredLimit;
    private final BigDecimal totalSpentToday;
    private final BigDecimal attemptedAmount;

    public DailyLimitExceededException(String message, LocalDate currentDate, BigDecimal configuredLimit, 
                                     BigDecimal totalSpentToday, BigDecimal attemptedAmount) {
        super(message);
        this.currentDate = currentDate;
        this.configuredLimit = configuredLimit;
        this.totalSpentToday = totalSpentToday;
        this.attemptedAmount = attemptedAmount;
    }
}