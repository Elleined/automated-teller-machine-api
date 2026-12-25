package com.elleined.atmmachineapi.service.machine.p2p;

import com.elleined.atmmachineapi.exception.InsufficientFundException;
import com.elleined.atmmachineapi.exception.SendingToHimselfException;
import com.elleined.atmmachineapi.exception.amount.NotValidAmountException;
import com.elleined.atmmachineapi.exception.limit.LimitExceptionPerDayException;
import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.PeerToPeerTransaction;
import com.elleined.atmmachineapi.repository.UserRepository;
import com.elleined.atmmachineapi.service.AppWalletService;
import com.elleined.atmmachineapi.service.fee.FeeService;
import com.elleined.atmmachineapi.service.transaction.p2p.PeerToPeerTransactionService;
import com.elleined.atmmachineapi.service.validator.p2p.PeerToPeerValidator;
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
class PeerToPeerServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PeerToPeerTransactionService peerToPeerTransactionService;

    @Mock
    private PeerToPeerValidator peerToPeerValidator;

    @Mock
    private FeeService feeService;

    @Mock
    private AppWalletService appWalletService;

    @InjectMocks
    private PeerToPeerServiceImpl peerToPeerService;

    @Test
    void peerToPeer_validTransfer_updatesBothBalancesAndRecordsFee() {
        // Arrange
        User sender = User.builder().id(1).balance(BigDecimal.valueOf(5000)).build();
        User receiver = User.builder().id(2).balance(BigDecimal.valueOf(1000)).build();
        BigDecimal amount = BigDecimal.valueOf(1000);
        PeerToPeerTransaction savedTx = PeerToPeerTransaction.builder().amount(amount).build();
        when(peerToPeerValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(peerToPeerValidator.reachedLimitAmountPerDay(eq(sender), any(BigDecimal.class))).thenReturn(false);
        BigDecimal fee = new BigDecimal("20.00");
        when(feeService.getP2pFee(any(BigDecimal.class))).thenReturn(fee);
        when(peerToPeerTransactionService.save(eq(sender), eq(receiver), eq(amount))).thenReturn(savedTx);

        // Act
        PeerToPeerTransaction result = peerToPeerService.peerToPeer(sender, receiver, amount);

        // Assert
        assertThat(result).isSameAs(savedTx);
        assertThat(sender.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(4000));
        assertThat(receiver.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(1980));
        verify(userRepository).save(sender);
        verify(userRepository).save(receiver);
        verify(appWalletService).addAndSaveBalance(fee);
    }

    @Test
    void peerToPeer_sendingToSelf_throwsSendingToHimselfException() {
        // Arrange
        User user = User.builder().id(1).balance(BigDecimal.valueOf(5000)).build();

        // Act
        Throwable thrown = catchThrowable(() -> peerToPeerService.peerToPeer(user, user, BigDecimal.valueOf(500)));

        // Assert
        assertThat(thrown).isInstanceOf(SendingToHimselfException.class);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void peerToPeer_invalidAmount_throwsNotValidAmountException() {
        // Arrange
        User sender = User.builder().id(1).balance(BigDecimal.valueOf(5000)).build();
        User receiver = User.builder().id(2).balance(BigDecimal.valueOf(1000)).build();
        when(peerToPeerValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> peerToPeerService.peerToPeer(sender, receiver, BigDecimal.ZERO));

        // Assert
        assertThat(thrown).isInstanceOf(NotValidAmountException.class);
    }

    @Test
    void peerToPeer_insufficientFunds_throwsInsufficientFundException() {
        // Arrange
        User sender = User.builder().id(1).balance(BigDecimal.valueOf(100)).build();
        User receiver = User.builder().id(2).balance(BigDecimal.valueOf(1000)).build();
        when(peerToPeerValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);

        // Act
        Throwable thrown = catchThrowable(() -> peerToPeerService.peerToPeer(sender, receiver, BigDecimal.valueOf(500)));

        // Assert
        assertThat(thrown).isInstanceOf(InsufficientFundException.class);
    }

    @Test
    void peerToPeer_dailyLimitReached_throwsLimitExceptionPerDayException() {
        // Arrange
        User sender = User.builder().id(1).balance(BigDecimal.valueOf(20_000)).build();
        User receiver = User.builder().id(2).balance(BigDecimal.valueOf(1000)).build();
        when(peerToPeerValidator.isNotValidAmount(any(BigDecimal.class))).thenReturn(false);
        when(peerToPeerValidator.reachedLimitAmountPerDay(eq(sender), any(BigDecimal.class))).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> peerToPeerService.peerToPeer(sender, receiver, BigDecimal.valueOf(5000)));

        // Assert
        assertThat(thrown).isInstanceOf(LimitExceptionPerDayException.class);
    }
}
