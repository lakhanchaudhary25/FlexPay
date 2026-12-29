package com.FlexPay.FlexPay.controller;


import com.FlexPay.FlexPay.dto.request.TransferRequest;
import com.FlexPay.FlexPay.dto.response.TransactionDetailResponse;
import com.FlexPay.FlexPay.dto.response.TransactionHistoryResponse;
import com.FlexPay.FlexPay.dto.response.TransferResponse;
import com.FlexPay.FlexPay.security.CustomUserDetails;
import com.FlexPay.FlexPay.services.TransferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransferService transferService;

    public TransactionController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> transferMoney(@Valid @RequestBody TransferRequest request, @AuthenticationPrincipal CustomUserDetails
                                                          userDetails,@RequestHeader("Idempotency-Key")@NotBlank(message = "Idempotency key cannot be blank")
                                                          @Size(max = 100, message = "Idempotency key is too long") String idempotencyKey){
        Long userId= userDetails.getID();
       TransferResponse response= transferService.transfer(request,userId,idempotencyKey);
       return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/Details")
    public ResponseEntity<TransactionDetailResponse> transactionDetail(@AuthenticationPrincipal CustomUserDetails userDetails){

        Long userId = userDetails.getID();
        return ResponseEntity.ok(transferService.getTransactionDetail(userId));
    }



}
