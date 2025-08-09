package com.itpc.server.models;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "wallet_accounts")
public class WalletAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String brand;
    private String bin;
    private String walletType;
    private String creditType;
    private String walletStatus;
    private Integer daysFrom;
    private Integer daysTo;
    private BigDecimal affectedWallet;
    private String accountingAccount;
    private String recordStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    // Getters y setters...
}