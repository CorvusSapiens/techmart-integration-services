package com.comp5348.group06.Bank.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RefundRequest {
    private Long refundId;
    private Integer cardCustomer;
    private Integer cardStore;
    private BigDecimal amount;

    public RefundRequest(Long refundId, BigDecimal amount){
        this.refundId = refundId;
        this.cardCustomer = 12345678;
        this.cardStore = 87654321;
        this.amount = amount;
    }
}
