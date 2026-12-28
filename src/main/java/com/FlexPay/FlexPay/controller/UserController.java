package com.FlexPay.FlexPay.controller;

import com.FlexPay.FlexPay.dto.request.ChangePasswordRequest;
import com.FlexPay.FlexPay.dto.response.PasswordChangeResponse;
import com.FlexPay.FlexPay.dto.response.RegisterUserResponse;
import com.FlexPay.FlexPay.entities.User;
import com.FlexPay.FlexPay.security.CustomUserDetails;
import com.FlexPay.FlexPay.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
@RequiredArgsConstructor
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<RegisterUserResponse> getUser(@AuthenticationPrincipal CustomUserDetails userDetails){

        Long userId = userDetails.getID();
        return ResponseEntity.status(HttpStatus.OK).body(userService.getUserById(userId));
    }

   @PutMapping("/passwords")
    public ResponseEntity<PasswordChangeResponse> changePassword(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody ChangePasswordRequest request){

        Long userId = userDetails.getID();

        return  ResponseEntity.status(HttpStatus.OK).body(userService.changePassword(request,userId));

   }

}
