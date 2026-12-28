package com.FlexPay.FlexPay.controller;


import com.FlexPay.FlexPay.dto.request.DepositRequest;
import com.FlexPay.FlexPay.dto.request.WithdrawRequest;
import com.FlexPay.FlexPay.dto.response.BalanceEnquiryResponse;
import com.FlexPay.FlexPay.dto.response.DepositResponse;
import com.FlexPay.FlexPay.dto.response.TransactionHistoryResponse;
import com.FlexPay.FlexPay.dto.response.WithdrawResponse;
import com.FlexPay.FlexPay.security.CustomUserDetails;
import com.FlexPay.FlexPay.services.TransferService;
import com.FlexPay.FlexPay.services.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wallets")
public class WalletController {
    private final WalletService walletService;
    private final TransferService transferService;
    public WalletController(WalletService walletService, TransferService transferService) {
        this.walletService = walletService;
        this.transferService = transferService;
    }

    @GetMapping("/balance")
    public ResponseEntity<BalanceEnquiryResponse> checkBalance(@AuthenticationPrincipal CustomUserDetails userDetails){
        Long userId = userDetails.getID();
        return ResponseEntity.ok(walletService.checkBalance(userId));
    }

    @PostMapping("/deposits")
    public ResponseEntity<DepositResponse> depositMoney( @AuthenticationPrincipal CustomUserDetails userDetails,
                                         @Valid @RequestBody DepositRequest request) {

        Long userId = userDetails.getID();
        return ResponseEntity.status(HttpStatus.CREATED).body(walletService.depositMoney(userId, request));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionHistoryResponse>> getTransactionHistory( @AuthenticationPrincipal CustomUserDetails userDetails){
        Long userId = userDetails.getID();
        return ResponseEntity.ok(transferService.getTransactionHistoryResponse(userId));
    }
    @PostMapping("/withdrawals")
    public ResponseEntity<WithdrawResponse> withdraw(@AuthenticationPrincipal CustomUserDetails userDetails, @Valid @RequestBody WithdrawRequest withdrawRequest){
        Long userId = userDetails.getID();
        return ResponseEntity.status(HttpStatus.CREATED).body(walletService.withdrawMoney(userId,withdrawRequest));
    }

}
