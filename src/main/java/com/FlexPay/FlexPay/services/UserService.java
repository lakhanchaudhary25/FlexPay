package com.FlexPay.FlexPay.services;

import com.FlexPay.FlexPay.dto.request.ChangePasswordRequest;
import com.FlexPay.FlexPay.dto.request.LoginRequest;
import com.FlexPay.FlexPay.dto.request.RegisterUserRequest;
import com.FlexPay.FlexPay.dto.request.UpdateUserProfileRequest;
import com.FlexPay.FlexPay.dto.response.LoginResponse;
import com.FlexPay.FlexPay.dto.response.LogoutResponse;
import com.FlexPay.FlexPay.dto.response.PasswordChangeResponse;
import com.FlexPay.FlexPay.dto.response.RegisterUserResponse;
import com.FlexPay.FlexPay.dto.response.UserProfileResponse;

public interface UserService {

    RegisterUserResponse registerUser(RegisterUserRequest request);
    LogoutResponse logoutUser(Long id);
    PasswordChangeResponse changePassword(ChangePasswordRequest request, Long id);
    LoginResponse loginUser(LoginRequest request);

    UserProfileResponse getUserProfile(Long id);
    UserProfileResponse updateUserProfile(Long id, UpdateUserProfileRequest request);
}





