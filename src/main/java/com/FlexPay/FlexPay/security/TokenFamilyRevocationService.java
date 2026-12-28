package com.FlexPay.FlexPay.security;

import com.FlexPay.FlexPay.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;
// seperate service to prevent proxy bypass with calling from same bean or this keyword
@RequiredArgsConstructor
@Service
public class TokenFamilyRevocationService {

    private final RefreshTokenRepository refreshTokenRepository;
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeTokenFamily(UUID familyId){
        refreshTokenRepository.revokeActiveTokensByFamilyId(
                familyId,
                Instant.now()
        );
    }



}
