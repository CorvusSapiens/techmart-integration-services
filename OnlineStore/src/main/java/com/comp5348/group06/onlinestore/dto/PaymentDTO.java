package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.Order;
import com.comp5348.group06.onlinestore.model.Payment;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentDTO {
    private long paymentId;
    private long externalPaymentId;
    private long orderId;
    private long customerId;
    private PaymentEnum.PaymentMethods paymentMethod;
    private int cardNumber;
    private int cardStore;
    private PaymentEnum.PaymentStatus paymentStatus;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String failureReason;
    private PaymentEnum.RefundStatus refundStatus;

    public PaymentDTO(Payment paymentEntity) {
        this.paymentId = paymentEntity.getPaymentId();
        this.externalPaymentId = paymentEntity.getExternalPaymentId();
        this.orderId = paymentEntity.getOrder().getOrderId();
        this.customerId = paymentEntity.getCustomer().getCustomerId();
        this.paymentMethod = paymentEntity.getPaymentMethod();
        this.cardNumber = paymentEntity.getCardNumber();
        this.cardStore = paymentEntity.getCardStore();
        this.paymentStatus = paymentEntity.getPaymentStatus();
        this.amount = paymentEntity.getAmount();
        this.createdAt = paymentEntity.getCreatedAt();
        this.updatedAt = paymentEntity.getUpdatedAt();
        this.failureReason = paymentEntity.getFailureReason();
        this.refundStatus = paymentEntity.getRefundStatus();
    }
}
