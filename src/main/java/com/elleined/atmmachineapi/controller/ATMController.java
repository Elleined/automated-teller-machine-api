package com.elleined.atmmachineapi.controller;

import com.elleined.atmmachineapi.dto.transaction.DepositTransactionDTO;
import com.elleined.atmmachineapi.dto.transaction.PeerToPeerTransactionDTO;
import com.elleined.atmmachineapi.dto.transaction.WithdrawTransactionDTO;
import com.elleined.atmmachineapi.mapper.transaction.DepositTransactionMapper;
import com.elleined.atmmachineapi.mapper.transaction.PeerToPeerTransactionMapper;
import com.elleined.atmmachineapi.mapper.transaction.WithdrawTransactionMapper;
import com.elleined.atmmachineapi.model.User;
import com.elleined.atmmachineapi.model.transaction.DepositTransaction;
import com.elleined.atmmachineapi.model.transaction.PeerToPeerTransaction;
import com.elleined.atmmachineapi.model.transaction.WithdrawTransaction;
import com.elleined.atmmachineapi.service.machine.deposit.DepositService;
import com.elleined.atmmachineapi.service.machine.p2p.PeerToPeerService;
import com.elleined.atmmachineapi.service.machine.withdraw.WithdrawService;
import com.elleined.atmmachineapi.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class ATMController {
    private final DepositService depositService;
    private final WithdrawService withdrawService;
    private final PeerToPeerService peerToPeerService;
    private final UserService userService;

    private final WithdrawTransactionMapper withdrawTransactionMapper;
    private final DepositTransactionMapper depositTransactionMapper;
    private final PeerToPeerTransactionMapper peerToPeerTransactionMapper;

    @PostMapping("/deposit")
    public DepositTransactionDTO deposit(@AuthenticationPrincipal User currentUser,
                                         @RequestParam("amount") BigDecimal amount) {

        DepositTransaction depositTransaction = depositService.deposit(currentUser, amount);
        return depositTransactionMapper.toDTO(depositTransaction);
    }

    @PostMapping("/withdraw")
    public WithdrawTransactionDTO withdraw(@AuthenticationPrincipal User currentUser,
                                           @RequestParam("amount") BigDecimal amount) {

        WithdrawTransaction withdrawTransaction = withdrawService.withdraw(currentUser, amount);
        return withdrawTransactionMapper.toDTO(withdrawTransaction);
    }

    @PostMapping("/peer-to-peer/{receiverId}")
    public PeerToPeerTransactionDTO peerToPeer(@AuthenticationPrincipal User sender,
                                               @RequestParam("amount") BigDecimal sentAmount,
                                               @PathVariable("receiverId") int receiverId) {

        User receiver = userService.getById(receiverId);
        PeerToPeerTransaction peerToPeerTransaction = peerToPeerService.peerToPeer(sender, receiver, sentAmount);
        return peerToPeerTransactionMapper.toDTO(peerToPeerTransaction);
    }
}
