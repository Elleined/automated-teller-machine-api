package com.elleined.atmmachineapi.service.validator.p2p;

import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.PeerToPeerTransaction;
import com.elleined.atmmachineapi.model.transaction.Transaction;
import com.elleined.atmmachineapi.repository.transaction.PeerToPeerTransactionRepository;
import com.elleined.atmmachineapi.service.validator.ATMLimitPerDayValidator;
import com.elleined.atmmachineapi.service.validator.ATMValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Qualifier("peerToPeerValidator")
public class PeerToPeerValidator implements ATMLimitPerDayValidator, ATMValidator {
    private final PeerToPeerTransactionRepository peerToPeerTransactionRepository;
    public static final int PEER_TO_PEER_LIMIT_PER_DAY = 10_000;

    @Override
    public boolean reachedLimitAmountPerDay(User sender, BigDecimal amount) {
        final LocalDateTime currentDateTimeMidnight = startOfToday();
        final LocalDateTime tomorrowMidnight = currentDateTimeMidnight.plusDays(1);
        List<PeerToPeerTransaction> sentMoneyTransactionByDateRange = peerToPeerTransactionRepository.findAllByDateRange(sender, currentDateTimeMidnight, tomorrowMidnight);

        return hasExceededDailyLimit(sentMoneyTransactionByDateRange, amount, PEER_TO_PEER_LIMIT_PER_DAY);
    }
}
