package com.FlexPay.FlexPay.entities;

import com.FlexPay.FlexPay.enums.AccountStatus;
import com.FlexPay.FlexPay.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
   @Column(nullable = false )
    private String name;
    @Column(nullable = false ,unique = true)
    private String phoneNumber;
    @Column(nullable = false ,unique = true)
    private String email;
    @Column(nullable = false )
    private String hashedPassword;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus accountStatus;

    private String profilePictureUrl;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    @OneToOne(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    private Wallet wallet;
    @Column(nullable = false)
    private int tokenVersion=0;
}
