package com.FlexPay.FlexPay.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter@AllArgsConstructor
@NoArgsConstructor
public class TransferResponse {

    private String message;

    private Long transactionId;
    private Long senderId;
    private Long recieverId;

    private LocalDateTime data;
}
