package com.comp5348.group06.onlinestore.model;

import com.comp5348.group06.onlinestore.status.PaymentEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
Using Bank System
Store payment information
 */
@Setter
@Getter
@NoArgsConstructor
@Entity
public class Payment {
    @Id
    @GeneratedValue
    private long paymentId;

    @Column
    private long externalPaymentId; //update when external service send confrimation

    @Version
    private int version;

    @OneToOne
    @JoinColumn(name = "order_id", referencedColumnName = "orderId", nullable = false)
    private CustomerOrder customerOrder;

    @ManyToOne
    @JoinColumn(name = "customer_id", referencedColumnName = "customerId", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentEnum.PaymentMethods paymentMethod;

    @Column(nullable = false)
    private int cardNumber;

    @Column(nullable = false)
    private int cardStore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentEnum.PaymentStatus paymentStatus;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column
    private String failureReason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentEnum.RefundStatus refundStatus;

    //constructor
    public Payment(CustomerOrder customerOrder, BigDecimal amount) {
        this.customerOrder = customerOrder;
        this.customer = customerOrder.getCustomer();
        this.amount = amount;
        this.paymentMethod = customerOrder.getPaymentMethod();
        this.cardNumber = 12345678;
        this.cardStore = 87654321;
    }

    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        this.paymentStatus = PaymentEnum.PaymentStatus.REQUESTED;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
