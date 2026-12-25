package com.elleined.atmmachineapi.service.fee;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@RequiredArgsConstructor
@Slf4j
@Transactional
@Service
public class FeeServiceImpl implements FeeService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public BigDecimal getWithdrawalFee(BigDecimal withdrawalAmount) {
        return calculatePercentage(withdrawalAmount, WITHDRAWAL_FEE_PERCENTAGE);
    }

    @Override
    public BigDecimal getDepositFee(BigDecimal depositedAmount) {
        return calculatePercentage(depositedAmount, DEPOSIT_FEE_PERCENTAGE);
    }

    @Override
    public BigDecimal getP2pFee(BigDecimal sentAmount) {
        return calculatePercentage(sentAmount, P2P_FEE_PERCENTAGE);
    }

    private BigDecimal calculatePercentage(BigDecimal amount, int percentage) {
        return amount.multiply(BigDecimal.valueOf(percentage))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
