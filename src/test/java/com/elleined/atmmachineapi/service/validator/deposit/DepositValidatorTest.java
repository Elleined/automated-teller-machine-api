package com.elleined.atmmachineapi.service.validator.deposit;

import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.DepositTransaction;
import com.elleined.atmmachineapi.repository.transaction.DepositTransactionRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepositValidatorTest {

    @Mock
    private DepositTransactionRepository depositTransactionRepository;

    @InjectMocks
    private DepositValidator depositValidator;

    @Test
    void isBelowMinimum_belowThreshold_returnsTrue() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(DepositValidator.MINIMUM_DEPOSIT_AMOUNT - 1);

        // Act
        boolean result = depositValidator.isBelowMinimum(amount);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void isBelowMinimum_atMinimum_returnsFalse() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(DepositValidator.MINIMUM_DEPOSIT_AMOUNT);

        // Act
        boolean result = depositValidator.isBelowMinimum(amount);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void isAboveMaximum_aboveThreshold_returnsTrue() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(DepositValidator.MAXIMUM_DEPOSIT_AMOUNT + 1);

        // Act
        boolean result = depositValidator.isAboveMaximum(amount);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void reachedLimitAmountPerDay_withinLimit_returnsFalse() {
        // Arrange
        User user = User.builder().id(1).build();
        DepositTransaction existing = DepositTransaction.builder()
                .amount(BigDecimal.valueOf(2000))
                .build();
        when(depositTransactionRepository.findAllByDateRange(
                eq(user),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existing));

        // Act
        boolean result = depositValidator.reachedLimitAmountPerDay(user, BigDecimal.valueOf(1000));

        // Assert
        assertThat(result).isFalse();
        verify(depositTransactionRepository).findAllByDateRange(
                eq(user),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    void reachedLimitAmountPerDay_exactLimit_returnsFalse() {
        // Arrange
        User user = User.builder().id(1).build();
        DepositTransaction existing = DepositTransaction.builder()
                .amount(BigDecimal.valueOf(8000))
                .build();
        when(depositTransactionRepository.findAllByDateRange(
                eq(user),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existing));

        // Act
        boolean result = depositValidator.reachedLimitAmountPerDay(user, BigDecimal.valueOf(2000));

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void reachedLimitAmountPerDay_overLimit_returnsTrue() {
        // Arrange
        User user = User.builder().id(1).build();
        DepositTransaction existing = DepositTransaction.builder()
                .amount(BigDecimal.valueOf(8000))
                .build();
        when(depositTransactionRepository.findAllByDateRange(
                eq(user),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existing));

        // Act
        boolean result = depositValidator.reachedLimitAmountPerDay(user, BigDecimal.valueOf(2500));

        // Assert
        assertThat(result).isTrue();
    }
}
