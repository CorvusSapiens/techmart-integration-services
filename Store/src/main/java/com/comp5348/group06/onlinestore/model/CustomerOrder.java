package com.comp5348.group06.onlinestore.model;

/*
Store order information
 */
import com.comp5348.group06.onlinestore.status.OrderEnum;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Setter
@Getter
@NoArgsConstructor
@Entity
public class CustomerOrder {
    @Id
    @GeneratedValue
    private long orderId;

    @Version
    private int version;

    @ManyToOne
    @JoinColumn(name = "customer_id", referencedColumnName = "customerId", nullable = false)
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "item_id", referencedColumnName = "itemId", nullable = false)
    private Item item;

    @Column(nullable = false)
    private int itemAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentEnum.PaymentMethods paymentMethod;

    @Column(nullable = false)
    private int cardNumber;

    @Column(nullable = false)
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderEnum.OrderStatus orderStatus;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    @OneToOne(mappedBy = "customerOrder", cascade = CascadeType.ALL)
    private Payment payment;

    @OneToMany(mappedBy = "customerOrder", cascade = CascadeType.ALL)
    private Collection<Delivery> deliveries = new ArrayList<>();

    @OneToMany(mappedBy = "customerOrder", cascade = CascadeType.ALL)
    private Collection<Email> emails = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column
    private String cancellationReason;


    //constructor
    public CustomerOrder(Customer customer, Item item, int itemAmount,
                         int cardNumber, String shippingAddress) {
        this.customer = customer;
        this.item = item;
        this.itemAmount = itemAmount;
        this.paymentMethod = PaymentEnum.PaymentMethods.CREDIT_CARD;
        this.cardNumber = cardNumber;
        this.shippingAddress = shippingAddress;
        this.totalPrice = BigDecimal.valueOf(item.getPrice()*itemAmount);
    }

    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        this.orderStatus = OrderEnum.OrderStatus.WAITING_CHECKING;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }


    public void setDelivery(Delivery delivery){
        deliveries.add(delivery);
    }

    public void setEmail(Email email){
        emails.add(email);
    }

}
