package com.comp5348.group06.Bank.dto;

import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.TransactionRecord;
import com.comp5348.group06.Bank.status.TransactionEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.comp5348.group06.Bank.status.TransactionEnum.TransactionType.PAYMENT;
import static com.comp5348.group06.Bank.status.TransactionEnum.TransactionType.REFUND;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionRecordDTO {
    private long id;
    private BigDecimal amount;
//    private LocalDateTime time;
    private Integer cardCustomer;
    private Integer cardStore;
//    private AccountDTO toAccount;
//    private AccountDTO fromAccount;
//    private String transactionType;
//    private String status;

    public TransactionRecordDTO(TransactionRecord transactionRecordEntity) {
        this.id = transactionRecordEntity.getTransactionRecordId();

        this.amount = transactionRecordEntity.getAmount();
//        this.time = transactionRecordEntity.getTime();
        this.cardCustomer = 12345678;
        this.cardStore = 87654321;
//        Account toAccount = transactionRecordEntity.getToAccount();
//        if (toAccount != null) {
//            this.toAccount = new AccountDTO(toAccount);
//        }
//        Account fromAccount = transactionRecordEntity.getFromAccount();
//        if (fromAccount != null) {
//            this.fromAccount = new AccountDTO(fromAccount);
//        }
//        this.transactionType = transactionRecordEntity.getTransactionType().name();
//        this.status = transactionRecordEntity.getStatus().name();
    }

}
