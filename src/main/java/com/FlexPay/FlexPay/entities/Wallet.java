package com.FlexPay.FlexPay.entities;

import com.FlexPay.FlexPay.enums.Role;
import com.FlexPay.FlexPay.enums.WalletStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="wallets")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //BigDecimal for precise Decimal Operations
    @Column(nullable = false)
    private BigDecimal balance;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WalletStatus walletStatus;
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "senderWallet")
    private List<Transaction> sentTransaction;

    @OneToMany(mappedBy = "receiverWallet")
    private List<Transaction> receivedTransactions;

}
