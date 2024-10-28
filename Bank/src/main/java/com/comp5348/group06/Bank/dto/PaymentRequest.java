package com.comp5348.group06.Bank.dto;

import com.comp5348.group06.Bank.model.TransactionRecord;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentRequest {
    private Long paymentId;
    private Integer cardCustomer;
    private Integer cardStore;
    private BigDecimal amount;

    public PaymentRequest(Long paymentId, BigDecimal amount){
        this.paymentId = paymentId;
        this.cardCustomer = 12345678;
        this.cardStore = 87654321;
        this.amount = amount;
    }

}
