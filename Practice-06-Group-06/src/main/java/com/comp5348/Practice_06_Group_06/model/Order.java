package com.comp5348.Practice_06_Group_06.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Getter
@NoArgsConstructor
@Entity
public class Order {
    @Id
    @GeneratedValue
    private long orderId;

    @Column(nullable = false)
    private String orderStatus;

    @Column(nullable = false)
    private LocalDateTime orderTime;

    @Column(nullable = false)
    private Integer itemAmount;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Customer customer;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Store store;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Item item;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "delivery_id", referencedColumnName = "id")
    private Delivery delivery;


    public Order(Customer customer, Store store, Item item, String orderStatus, Integer itemAmount){
        this.customer = customer;
        this.store = store;
        this.item = item;
        this.orderStatus = orderStatus;
        this.orderTime = LocalDateTime.now();
        this.itemAmount = itemAmount;
    }
}
