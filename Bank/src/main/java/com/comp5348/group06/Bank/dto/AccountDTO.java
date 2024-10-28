package com.comp5348.group06.Bank.dto;

import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.TransactionRecord;
import com.comp5348.group06.Bank.status.TransactionEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.beans.BeanInfo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AccountDTO {
    private Long id;
    private CustomerDTO customer;
    private String accountName;
    private String accountNumber;
    private BigDecimal balance;
    private TransactionEnum.PaymentMethods paymentMethods;
    private TransactionEnum.AccountType accountType;

    /**
     * The set of transaction records associated with the account.
     */
    private Set<TransactionRecordDTO> transactionRecords = new HashSet<>();


    /**
     * Constructs an AccountDTO from an Account entity.
     *
     * @param accountEntity the account entity
     */
    public AccountDTO(Account accountEntity) {
        this(accountEntity, false);
    }

    /**
     * Constructs an AccountDTO from an Account entity.
     *
     * @param accountEntity          the account entity
     * @param includeRelatedEntities whether to include related entities
     */
    public AccountDTO(Account accountEntity, boolean includeRelatedEntities) {
        this.id = accountEntity.getAccountId();
        this.balance = accountEntity.getBalance();
        this.accountName = accountEntity.getAccountName();
        this.accountNumber = accountEntity.getAccountNumber();
        this.paymentMethods = accountEntity.getPaymentMethods();
        this.accountType = accountEntity.getAccountType();

        if (includeRelatedEntities) {
            this.customer = new CustomerDTO(accountEntity.getCustomer());
            for (TransactionRecord fromTransactionRecord : accountEntity.getFromTransactionRecords()) {
                transactionRecords.add(new TransactionRecordDTO(fromTransactionRecord));
            }
            for (TransactionRecord toTransactionRecord : accountEntity.getToTransactionRecords()) {
                transactionRecords.add(new TransactionRecordDTO(toTransactionRecord));
            }
        }
    }
}