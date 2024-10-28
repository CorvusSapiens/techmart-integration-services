package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.status.OrderEnum;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDTO {
    private Long orderId;
    private Long customerId;
    private long itemId;
    private int itemAmount;
    private PaymentEnum.PaymentMethods paymentMethod;
    private int cardNumber;
    private Long paymentId;
    private String shippingAddress;
    private OrderEnum.OrderStatus orderStatus;
    private BigDecimal totalPrice;
    private String cancellationReason;
    private Collection<Long> deliveryIds = new ArrayList<>();
    private Collection<Long> emailIds = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public OrderDTO(CustomerOrder customerOrderEntity) {
        this.orderId = customerOrderEntity.getOrderId();
        this.customerId = customerOrderEntity.getCustomer().getCustomerId();
        this.itemId = customerOrderEntity.getItem().getItemId();
        this.itemAmount = customerOrderEntity.getItemAmount();
        this.paymentMethod = customerOrderEntity.getPaymentMethod();
        this.cardNumber = customerOrderEntity.getCardNumber();
        this.paymentId = customerOrderEntity.getPayment().getPaymentId();
        this.shippingAddress = customerOrderEntity.getShippingAddress();
        this.orderStatus = customerOrderEntity.getOrderStatus();
        this.totalPrice = customerOrderEntity.getTotalPrice();
        this.cancellationReason = customerOrderEntity.getCancellationReason();
        customerOrderEntity.getDeliveries().forEach(delivery ->
                this.deliveryIds.add(delivery.getDeliveryId()));
        customerOrderEntity.getEmails().forEach(email ->
                this.emailIds.add(email.getEmailId()));
        this.createdAt = customerOrderEntity.getCreatedAt();
        this.updatedAt = customerOrderEntity.getUpdatedAt();
    }

}
