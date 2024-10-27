package com.comp5348.group06.Bank.model;

import com.comp5348.group06.Bank.status.TransactionEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@Entity
public class TransactionRecord {
    @Id
    @GeneratedValue
    private long transactionRecordId;

    @Column(nullable = false)
    private Double amount;

    private String memo;

    @Column(nullable = false)
    private LocalDateTime time;

    @Getter
    @ManyToOne
    @JoinColumn
    private Account toAccount;

    @Getter
    @ManyToOne
    @JoinColumn
    private Account fromAccount;

    @Version
    private int version;

    @Enumerated(EnumType.STRING)
    private TransactionEnum.TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    private TransactionEnum.TransactionStatus status;

    public TransactionRecord(Double amount, Account fromAccount, Account toAccount, String memo, TransactionEnum.TransactionType transactionType, TransactionEnum.TransactionStatus status) {
        this.amount = amount;
        this.time = LocalDateTime.now();
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.memo = memo;
        this.transactionType = transactionType;
        this.status = status;
    }

}
