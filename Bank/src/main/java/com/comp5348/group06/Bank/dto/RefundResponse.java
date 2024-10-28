package com.comp5348.group06.Bank.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RefundResponse {
    private Long refundId;
    private Long externalId;
    private String refundStatus;

    public RefundResponse(Long refundId, Long externalId, String refundStatus){
        this.refundId = refundId;
        this.externalId = externalId;
        this.refundStatus = refundStatus;
    }
}
