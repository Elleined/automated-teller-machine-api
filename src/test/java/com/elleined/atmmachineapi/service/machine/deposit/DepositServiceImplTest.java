package com.elleined.atmmachineapi.service.machine.deposit;

import com.elleined.atmmachineapi.exception.amount.ATMMaximumAmountException;
import com.elleined.atmmachineapi.exception.amount.ATMMinimumAmountException;
import com.elleined.atmmachineapi.exception.amount.NotValidAmountException;
import com.elleined.atmmachineapi.exception.limit.LimitExceptionPerDayException;
import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.DepositTransaction;
import com.elleined.atmmachineapi.repository.UserRepository;
import com.elleined.atmmachineapi.service.AppWalletService;
import com.elleined.atmmachineapi.service.fee.FeeService;
import com.elleined.atmmachineapi.service.transaction.deposit.DepositTransactionService;
import com.elleined.atmmachineapi.service.validator.deposit.DepositValidator;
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
class DepositServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepositTransactionService depositTransactionService;

    @Mock
    private DepositValidator depositValidator;

    @Mock
    private FeeService feeService;

    @Mock
    private AppWalletService appWalletService;

    @InjectMocks
    private DepositServiceImpl depositService;

    @Test
    void deposit_validAmount_updatesBalanceAndSavesTransaction() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(1000)).build();
        BigDecimal amount = BigDecimal.valueOf(1000);
        BigDecimal fee = new BigDecimal("20.00");
        DepositTransaction savedTx = DepositTransaction.builder().amount(amount).build();
        when(depositValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.isBelowMinimum(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.isAboveMaximum(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.reachedLimitAmountPerDay(eq(user), any(BigDecimal.class))).thenReturn(false);
        when(feeService.getDepositFee(any(BigDecimal.class))).thenReturn(fee);
        when(depositTransactionService.save(eq(user), eq(amount))).thenReturn(savedTx);

        // Act
        DepositTransaction result = depositService.deposit(user, amount);

        // Assert
        assertThat(result).isSameAs(savedTx);
        assertThat(user.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(1980));
        verify(userRepository).save(user);
        verify(appWalletService).addAndSaveBalance(fee);
    }

    @Test
    void deposit_invalidAmount_throwsNotValidAmountException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(1000)).build();
        when(depositValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> depositService.deposit(user, BigDecimal.ZERO));

        // Assert
        assertThat(thrown).isInstanceOf(NotValidAmountException.class);
        verify(userRepository, never()).save(any(User.class));
        verify(appWalletService, never()).addAndSaveBalance(any(BigDecimal.class));
    }

    @Test
    void deposit_belowMinimum_throwsATMMinimumAmountException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(1000)).build();
        when(depositValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.isBelowMinimum(any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> depositService.deposit(user, BigDecimal.valueOf(100)));

        // Assert
        assertThat(thrown).isInstanceOf(ATMMinimumAmountException.class);
    }

    @Test
    void deposit_aboveMaximum_throwsATMMaximumAmountException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(1000)).build();
        when(depositValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.isBelowMinimum(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.isAboveMaximum(any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> depositService.deposit(user, BigDecimal.valueOf(20_000)));

        // Assert
        assertThat(thrown).isInstanceOf(ATMMaximumAmountException.class);
    }

    @Test
    void deposit_dailyLimitReached_throwsLimitExceptionPerDayException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(1000)).build();
        when(depositValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.isBelowMinimum(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.isAboveMaximum(any(BigDecimal.class))).thenReturn(false);
        when(depositValidator.reachedLimitAmountPerDay(eq(user), any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> depositService.deposit(user, BigDecimal.valueOf(5000)));

        // Assert
        assertThat(thrown).isInstanceOf(LimitExceptionPerDayException.class);
    }
}
