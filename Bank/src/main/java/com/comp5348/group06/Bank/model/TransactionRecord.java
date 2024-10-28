package com.comp5348.group06.Bank.model;

import com.comp5348.group06.Bank.status.TransactionEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
public class TransactionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Long transactionRecordId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime time;

    @Version
    private int version;

    @ManyToOne
    @JoinColumn
    private Account toAccount;

    @ManyToOne
    @JoinColumn
    private Account fromAccount;

    @Enumerated(EnumType.STRING)
    private TransactionEnum.TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    private TransactionEnum.TransactionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionEnum.PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionEnum.RefundStatus refundStatus;

    public TransactionRecord(BigDecimal amount, TransactionEnum.TransactionType transactionType, TransactionEnum.TransactionStatus status) {
        this.amount = amount;
        this.time = LocalDateTime.now();
        this.transactionType = transactionType;
        this.status = status;
    }

    public TransactionRecord(BigDecimal amount, TransactionEnum.TransactionType transactionType, TransactionEnum.PaymentStatus paymentStatus){
        this.amount = amount;
        this.time = LocalDateTime.now();
        this.transactionType = transactionType;
        this.paymentStatus = paymentStatus;
    }

    public TransactionRecord(BigDecimal amount, TransactionEnum.TransactionType transactionType, TransactionEnum.RefundStatus refundStatus){
        this.amount = amount;
        this.time = LocalDateTime.now();
        this.transactionType = transactionType;
        this.refundStatus = refundStatus;
    }

}
