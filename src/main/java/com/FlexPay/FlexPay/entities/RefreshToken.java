package com.FlexPay.FlexPay.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;
@Data
@Entity
@NoArgsConstructor
@Table(name="refresh_token")
public class RefreshToken {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "user_id", nullable = false)
        private User user;

        @Column(nullable = false, unique = true)
        private String tokenHash;

        @Column(nullable = false)
        private UUID familyId;

        @Column(nullable = false)
        private Instant expiresAt;

        private Instant revokedAt;

        private Instant createdAt;
    }
