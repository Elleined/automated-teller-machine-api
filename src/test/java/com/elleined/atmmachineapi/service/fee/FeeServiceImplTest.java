package com.elleined.atmmachineapi.service.fee;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FeeServiceImplTest {

    private final FeeServiceImpl feeService = new FeeServiceImpl();

    @Test
    void getWithdrawalFee_validAmount_returnsTwoPercent() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(1000);

        // Act
        BigDecimal fee = feeService.getWithdrawalFee(amount);

        // Assert
        assertThat(fee).isEqualByComparingTo(new BigDecimal("20.00"));
    }

    @Test
    void getDepositFee_validAmount_returnsTwoPercent() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(500);

        // Act
        BigDecimal fee = feeService.getDepositFee(amount);

        // Assert
        assertThat(fee).isEqualByComparingTo(new BigDecimal("10.00"));
    }

    @Test
    void getP2pFee_fractionalAmount_preservesPrecision() {
        // Arrange
        BigDecimal amount = new BigDecimal("1250.50");

        // Act
        BigDecimal fee = feeService.getP2pFee(amount);

        // Assert
        assertThat(fee).isEqualByComparingTo(new BigDecimal("25.01"));
    }

    @Test
    void getDepositFee_zeroAmount_returnsZero() {
        // Arrange
        BigDecimal amount = BigDecimal.ZERO;

        // Act
        BigDecimal fee = feeService.getDepositFee(amount);

        // Assert
        assertThat(fee).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
