package com.FlexPay.FlexPay.dto.response;

import com.FlexPay.FlexPay.enums.AccountStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String name;
    private String phoneNumber;
    private String email;
    private String profilePictureUrl;
    private AccountStatus status;
}