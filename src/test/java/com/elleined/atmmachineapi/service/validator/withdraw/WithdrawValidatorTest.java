package com.elleined.atmmachineapi.service.validator.withdraw;

import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.WithdrawTransaction;
import com.elleined.atmmachineapi.repository.transaction.WithdrawTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WithdrawValidatorTest {

    @Mock
    private WithdrawTransactionRepository withdrawTransactionRepository;

    @InjectMocks
    private WithdrawValidator withdrawValidator;

    @Test
    void isBelowMinimum_belowThreshold_returnsTrue() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(WithdrawValidator.MINIMUM_WITHDRAW_AMOUNT - 1);

        // Act
        boolean result = withdrawValidator.isBelowMinimum(amount);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void isAboveMaximum_aboveThreshold_returnsTrue() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(WithdrawValidator.MAXIMUM_WITHDRAW_AMOUNT + 1);

        // Act
        boolean result = withdrawValidator.isAboveMaximum(amount);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void reachedLimitAmountPerDay_withinLimit_returnsFalse() {
        // Arrange
        User user = User.builder().id(1).build();
        WithdrawTransaction existing = WithdrawTransaction.builder()
                .amount(BigDecimal.valueOf(3000))
                .build();
        when(withdrawTransactionRepository.findAllByDateRange(
                eq(user),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existing));

        // Act
        boolean result = withdrawValidator.reachedLimitAmountPerDay(user, BigDecimal.valueOf(1000));

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void reachedLimitAmountPerDay_exceedsLimit_returnsTrue() {
        // Arrange
        User user = User.builder().id(1).build();
        WithdrawTransaction existing = WithdrawTransaction.builder()
                .amount(BigDecimal.valueOf(9000))
                .build();
        when(withdrawTransactionRepository.findAllByDateRange(
                eq(user),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existing));

        // Act
        boolean result = withdrawValidator.reachedLimitAmountPerDay(user, BigDecimal.valueOf(1500));

        // Assert
        assertThat(result).isTrue();
    }
}
