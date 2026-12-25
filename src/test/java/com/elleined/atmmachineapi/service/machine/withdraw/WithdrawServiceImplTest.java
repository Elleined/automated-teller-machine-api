package com.elleined.atmmachineapi.service.machine.withdraw;

import com.elleined.atmmachineapi.exception.InsufficientFundException;
import com.elleined.atmmachineapi.exception.amount.ATMMaximumAmountException;
import com.elleined.atmmachineapi.exception.amount.ATMMinimumAmountException;
import com.elleined.atmmachineapi.exception.limit.LimitExceptionPerDayException;
import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.WithdrawTransaction;
import com.elleined.atmmachineapi.repository.UserRepository;
import com.elleined.atmmachineapi.service.AppWalletService;
import com.elleined.atmmachineapi.service.fee.FeeService;
import com.elleined.atmmachineapi.service.transaction.withdraw.WithdrawTransactionService;
import com.elleined.atmmachineapi.service.validator.withdraw.WithdrawValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WithdrawServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WithdrawTransactionService withdrawTransactionService;

    @Mock
    private WithdrawValidator withdrawValidator;

    @Mock
    private FeeService feeService;

    @Mock
    private AppWalletService appWalletService;

    @InjectMocks
    private WithdrawServiceImpl withdrawService;

    @Test
    void withdraw_validAmount_deductsBalanceAndSavesTransaction() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(5000)).build();
        BigDecimal amount = BigDecimal.valueOf(1000);
        WithdrawTransaction savedTx = WithdrawTransaction.builder().amount(amount).build();
        when(withdrawValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.isBelowMinimum(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.isAboveMaximum(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.reachedLimitAmountPerDay(eq(user), any(BigDecimal.class))).thenReturn(false);
        BigDecimal fee = new BigDecimal("20.00");
        when(feeService.getWithdrawalFee(any(BigDecimal.class))).thenReturn(fee);
        when(withdrawTransactionService.save(eq(user), eq(amount))).thenReturn(savedTx);

        // Act
        WithdrawTransaction result = withdrawService.withdraw(user, amount);

        // Assert
        assertThat(result).isSameAs(savedTx);
        assertThat(user.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(4000));
        verify(userRepository).save(user);
        verify(appWalletService).addAndSaveBalance(fee);
    }

    @Test
    void withdraw_insufficientFunds_throwsInsufficientFundException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(100)).build();
        when(withdrawValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);

        // Act
        Throwable thrown = catchThrowable(() -> withdrawService.withdraw(user, BigDecimal.valueOf(1000)));

        // Assert
        assertThat(thrown).isInstanceOf(InsufficientFundException.class);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void withdraw_belowMinimum_throwsATMMinimumAmountException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(5000)).build();
        when(withdrawValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.isBelowMinimum(any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> withdrawService.withdraw(user, BigDecimal.valueOf(100)));

        // Assert
        assertThat(thrown).isInstanceOf(ATMMinimumAmountException.class);
    }

    @Test
    void withdraw_aboveMaximum_throwsATMMaximumAmountException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(20_000)).build();
        when(withdrawValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.isBelowMinimum(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.isAboveMaximum(any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> withdrawService.withdraw(user, BigDecimal.valueOf(15_000)));

        // Assert
        assertThat(thrown).isInstanceOf(ATMMaximumAmountException.class);
    }

    @Test
    void withdraw_dailyLimitReached_throwsLimitExceptionPerDayException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(20_000)).build();
        when(withdrawValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.isBelowMinimum(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.isAboveMaximum(any(BigDecimal.class))).thenReturn(false);
        when(withdrawValidator.reachedLimitAmountPerDay(eq(user), any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> withdrawService.withdraw(user, BigDecimal.valueOf(5000)));

        // Assert
        assertThat(thrown).isInstanceOf(LimitExceptionPerDayException.class);
    }
}
