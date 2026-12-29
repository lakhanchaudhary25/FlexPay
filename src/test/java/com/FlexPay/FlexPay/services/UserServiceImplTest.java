package com.FlexPay.FlexPay.services;

import com.FlexPay.FlexPay.dto.request.UpdateUserProfileRequest;
import com.FlexPay.FlexPay.entities.User;
import com.FlexPay.FlexPay.enums.AccountStatus;
import com.FlexPay.FlexPay.mapper.UserMapper;
import com.FlexPay.FlexPay.repository.UserRepository;
import com.FlexPay.FlexPay.security.JwtService;
import com.FlexPay.FlexPay.security.RefreshTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    @Test
    void updateUserProfileChangesOnlySuppliedProfileFields() {
        UserRepository userRepository = mock(UserRepository.class);
        User user = new User();
        user.setId(42L);
        user.setName("Original Name");
        user.setEmail("user@example.com");
        user.setPhoneNumber("9876543210");
        user.setProfilePictureUrl("https://example.com/old.png");
        user.setAccountStatus(AccountStatus.ACTIVE);
        when(userRepository.findById(42L)).thenReturn(Optional.of(user));

        UserServiceImpl userService = new UserServiceImpl(
                mock(PasswordEncoder.class),
                mock(RefreshTokenService.class),
                userRepository,
                new UserMapper(),
                mock(AuthenticationManager.class),
                mock(JwtService.class)
        );

        UpdateUserProfileRequest request = new UpdateUserProfileRequest();
        request.setName("  Updated Name  ");
        request.setProfilePictureUrl("");

        var response = userService.updateUserProfile(42L, request);

        assertEquals("Updated Name", user.getName());
        assertNull(user.getProfilePictureUrl());
        assertEquals("user@example.com", user.getEmail());
        assertEquals("9876543210", user.getPhoneNumber());
        assertEquals("Updated Name", response.getName());
        assertNull(response.getProfilePictureUrl());
    }
}