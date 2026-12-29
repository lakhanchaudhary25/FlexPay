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
import com.FlexPay.FlexPay.entities.User;
import com.FlexPay.FlexPay.entities.Wallet;
import com.FlexPay.FlexPay.enums.AccountStatus;
import com.FlexPay.FlexPay.enums.Role;
import com.FlexPay.FlexPay.enums.WalletStatus;
import com.FlexPay.FlexPay.exception.EmailAlreadyExistsException;
import com.FlexPay.FlexPay.exception.IncorrectCurrentPasswordException;
import com.FlexPay.FlexPay.exception.PhoneNumberAlreadyExists;
import com.FlexPay.FlexPay.mapper.UserMapper;
import com.FlexPay.FlexPay.repository.UserRepository;
import com.FlexPay.FlexPay.security.CustomUserDetails;
import com.FlexPay.FlexPay.security.JwtService;
import com.FlexPay.FlexPay.security.RefreshTokenService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {


    //****** Dependency Injection in my FlexPay using Constructor injection ************************//
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    @Override
    public LoginResponse loginUser(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
        ));
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

          User user = userDetails.getUser();
        if (user == null) {
            throw new UsernameNotFoundException("Authenticated user not found");
        }
        UUID familyId = UUID.randomUUID();

       String refreshToken= refreshTokenService.createRefreshToken(
                user,
                familyId
        );

        String accessToken = jwtService.generateToken(authentication, userDetails.getTokenVersion());

        return   userMapper.toLoginResponse( refreshToken,
                accessToken,
                "Bearer",
                "Logged in successfully");

    }

    @Override
    public UserProfileResponse getUserProfile(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return userMapper.toProfileResponse(user);
    }

    @Transactional
    @Override
    public UserProfileResponse updateUserProfile(Long id, UpdateUserProfileRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (request.getName() != null) {
            user.setName(request.getName().trim());
        }
        if (request.getProfilePictureUrl() != null) {
            String profilePictureUrl = request.getProfilePictureUrl().trim();
            user.setProfilePictureUrl(profilePictureUrl.isEmpty() ? null : profilePictureUrl);
        }

        return userMapper.toProfileResponse(user);
    }

    @Transactional
    @Override
    public RegisterUserResponse registerUser(RegisterUserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists" + request.getEmail());

        }
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new PhoneNumberAlreadyExists("Phone number already exists." + request.getPhoneNumber());
        }
        User user = userMapper.toEntity(request);
        user.setRole(Role.USER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setHashedPassword(
                passwordEncoder.encode(request.getPassword())
        );
        Wallet wallet = new Wallet();
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setWalletStatus(WalletStatus.ACTIVE);
        wallet.setUser(user);
        user.setWallet(wallet);
        User savedUser = userRepository.save
                (user);

        return userMapper.toResponse(savedUser);


    }
    @Transactional
    @Override
    public LogoutResponse logoutUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(()->
              new  UsernameNotFoundException("user Not Found"));

        user.setTokenVersion(user.getTokenVersion()+1);
        refreshTokenService.revokeAllForUser(user.getId());
        return new LogoutResponse("Logged out successfully");

    }

    @Transactional
    @Override
    public PasswordChangeResponse changePassword(ChangePasswordRequest request, Long id) {

        User user = userRepository.findById(id).orElseThrow
                (() -> new UsernameNotFoundException("user Not found " + id));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getHashedPassword())){
            throw new IncorrectCurrentPasswordException("Incorrect password entered");}
        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getHashedPassword())) {
            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }
            user.setHashedPassword(passwordEncoder.encode(request.getNewPassword()));

            user.setTokenVersion(user.getTokenVersion() + 1);
            refreshTokenService.revokeAllForUser(user.getId());

            return new PasswordChangeResponse("Password changed successfully");



    }
}