package com.comp5348.group06.Bank.dto;

import com.comp5348.group06.Bank.model.TransactionRecord;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentResponse {
    private Long paymentId;
    private Long externalId;
    private String paymentStatus;
    private String failureReason;

    public PaymentResponse(Long paymentId, Long externalId, String paymentStatus, String failureReason){
        this.paymentId = paymentId;
        this.externalId = externalId;
        this.paymentStatus = paymentStatus;
        this.failureReason = failureReason;
    }
}
