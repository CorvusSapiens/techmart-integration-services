package com.comp5348.group06.Bank.model;

import com.comp5348.group06.Bank.status.TransactionEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Column(name = "account_id")
    private Long accountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "account_name", nullable = false)
    private String accountName;

    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    @Column(name = "balance", nullable = false)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_methods")
    private TransactionEnum.PaymentMethods paymentMethods;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type")
    private TransactionEnum.AccountType accountType;

    @OneToMany(mappedBy = "fromAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TransactionRecord> fromTransactionRecords = new HashSet<>();

    @OneToMany(mappedBy = "toAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TransactionRecord> toTransactionRecords = new HashSet<>();

    @Column
    private Long accountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private String accountName;

    @Column(nullable = false)
    private String accountNumber;

    @Column(nullable = false)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column
    private TransactionEnum.PaymentMethods paymentMethods;

    @Enumerated(EnumType.STRING)
    @Column
    private TransactionEnum.AccountType accountType;

    @OneToMany(mappedBy = "fromAccount")
    private Collection<TransactionRecord> fromTransactionRecords;

    @OneToMany(mappedBy = "toAccount")
    private Collection<TransactionRecord> toTransactionRecords;

    public Account(Customer customer, String name) {
        this.customer = customer;
        this.accountName = name;
        this.fromTransactionRecords = new ArrayList<>();
        this.toTransactionRecords = new ArrayList<>();
    }

    public Account(Customer customer, String accountName, String accountNumber, BigDecimal balance) {
        this.customer = customer;
        this.accountName = accountName;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }
//    public Account(String accountName, String accountNumber){
//        this.accountName = "Customer";
//        this.accountNumber = "12345678";
//    }

}

