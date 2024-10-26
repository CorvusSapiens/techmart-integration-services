package com.comp5348.group06.onlinestore.model;

/*
Store order information
 */
import com.comp5348.group06.onlinestore.status.OrderEnum;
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
public class Order {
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

    @Column
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payment payment;

    @Column(nullable = false)
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderEnum.OrderStatus orderStatus;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    @Column
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private Collection<Delivery> deliveries = new ArrayList<>();

    @Column
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private Collection<Email> emails = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column
    private String cancellationReason;


    //constructor
    public Order(Customer customer, Item item, int itemAmount, BigDecimal totalPrice, String shippingAddress) {
        this.customer = customer;
        this.item = item;
        this.itemAmount = itemAmount;
        this.shippingAddress = shippingAddress;
        this.totalPrice = totalPrice;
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

    public void cancelOrder(String reason) {
        this.cancellationReason = reason;
        this.orderStatus = OrderEnum.OrderStatus.CANCELLED;
    }

    public void setDelivery(Delivery delivery){
        deliveries.add(delivery);
    }

    public void setEmail(Email email){
        emails.add(email);
    }

}
