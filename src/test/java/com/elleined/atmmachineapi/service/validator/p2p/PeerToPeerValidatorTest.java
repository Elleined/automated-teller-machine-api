package com.elleined.atmmachineapi.service.validator.p2p;

import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.PeerToPeerTransaction;
import com.elleined.atmmachineapi.repository.transaction.PeerToPeerTransactionRepository;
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
class PeerToPeerValidatorTest {

    @Mock
    private PeerToPeerTransactionRepository peerToPeerTransactionRepository;

    @InjectMocks
    private PeerToPeerValidator peerToPeerValidator;

    @Test
    void reachedLimitAmountPerDay_withinLimit_returnsFalse() {
        // Arrange
        User sender = User.builder().id(1).build();
        PeerToPeerTransaction existing = PeerToPeerTransaction.builder()
                .amount(BigDecimal.valueOf(3000))
                .build();
        when(peerToPeerTransactionRepository.findAllByDateRange(
                eq(sender),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existing));

        // Act
        boolean result = peerToPeerValidator.reachedLimitAmountPerDay(sender, BigDecimal.valueOf(2000));

        // Assert
        assertThat(result).isFalse();
        verify(peerToPeerTransactionRepository).findAllByDateRange(
                eq(sender),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    void reachedLimitAmountPerDay_exactLimit_returnsFalse() {
        // Arrange
        User sender = User.builder().id(1).build();
        PeerToPeerTransaction existing = PeerToPeerTransaction.builder()
                .amount(BigDecimal.valueOf(7000))
                .build();
        when(peerToPeerTransactionRepository.findAllByDateRange(
                eq(sender),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existing));

        // Act
        boolean result = peerToPeerValidator.reachedLimitAmountPerDay(sender, BigDecimal.valueOf(3000));

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void reachedLimitAmountPerDay_overLimit_returnsTrue() {
        // Arrange
        User sender = User.builder().id(1).build();
        PeerToPeerTransaction existing = PeerToPeerTransaction.builder()
                .amount(BigDecimal.valueOf(8500))
                .build();
        when(peerToPeerTransactionRepository.findAllByDateRange(
                eq(sender),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existing));

        // Act
        boolean result = peerToPeerValidator.reachedLimitAmountPerDay(sender, BigDecimal.valueOf(2000));

        // Assert
        assertThat(result).isTrue();
    }
}
