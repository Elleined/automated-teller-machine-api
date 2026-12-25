package com.elleined.atmmachineapi.service.validator;

import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public interface ATMLimitPerDayValidator {
    ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Manila");

    boolean reachedLimitAmountPerDay(User currentUser, BigDecimal amount);

    default LocalDateTime startOfToday() {
        return LocalDate.now(DEFAULT_ZONE).atStartOfDay();
    }

    default boolean hasExceededDailyLimit(List<? extends Transaction> transactions,
                                          BigDecimal amount,
                                          int dailyLimit) {
        BigDecimal totalByDateRange = transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalByDateRange.add(amount).compareTo(BigDecimal.valueOf(dailyLimit)) > 0;
    }
}