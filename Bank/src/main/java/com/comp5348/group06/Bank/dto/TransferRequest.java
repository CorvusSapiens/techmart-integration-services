package com.comp5348.group06.Bank.dto;

import com.comp5348.group06.Bank.status.TransactionEnum;
import com.comp5348.group06.Bank.status.TransferBalanceLockingMode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

@Data
public class TransferRequest {
    public Long toCustomerId;
    public Long toAccountId;
    public Double amount;
    public String memo;
    public TransactionEnum.TransactionType transactionType;
    public TransactionEnum.TransactionStatus transactionStatus;

//    private TransferBalanceLockingMode lockingMode = TransferBalanceLockingMode.OPTIMISTIC_LOCK;

    public TransferRequest() {}

    @JsonCreator
    public TransferRequest(
            @JsonProperty("toCustomerId") Long toCustomerId,
            @JsonProperty("toAccountId") Long toAccountId,
            @JsonProperty("amount") Double amount,
            @JsonProperty("memo") String memo,
            @JsonProperty("transactionType") TransactionEnum.TransactionType transactionType,
            @JsonProperty("transactionStatus") TransactionEnum.TransactionStatus transactionStatus
//            @JsonProperty("lockingMode") TransferBalanceLockingMode lockingMode
    ) {
        this.toCustomerId = toCustomerId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.memo = memo;
        this.transactionType = transactionType;
        this.transactionStatus = transactionStatus;
//        this.lockingMode = (lockingMode != null) ? lockingMode : TransferBalanceLockingMode.OPTIMISTIC_LOCK;
    }

//    public long getToCustomerId() {
//        return toCustomerId;
//    }
//
//    public long getToAccountId() {
//        return toAccountId;
//    }
//
//    public double getAmount() {
//        return amount;
//    }
//
//    public String getMemo() {
//        return memo;
//    }

//    public TransferBalanceLockingMode getLockingMode() {
//        return lockingMode;
//    }
//
//    @JsonSetter(nulls = Nulls.SKIP)
//    public void setLockingMode(TransferBalanceLockingMode lockingMode) {
//        if (lockingMode != null) {
//            this.lockingMode = lockingMode;
//        }
//    }
}
