package com.comp5348.Practice_06_Group_06.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Item {
    @Id
    @GeneratedValue
    private long itemId;

    @Column(nullable = false)
    private String itemName;

    @Column(nullable = false)
    private Double itemPrice;

    @Column(nullable = false)
    private Integer itemTotalAmount;

    @OneToMany(mappedBy = "item")
    private Collection<Order> orders;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Store store;

    @OneToMany(mappedBy = "item")
    private Collection<Warehouse> warehouses;

    public Item(Store store, String itemName, Double itemPrice, Integer itemTotalAmount){
        this.store = store;
        this.itemName = itemName;
        this.itemPrice = itemPrice;
        this.itemTotalAmount = itemTotalAmount;
        this.orders = new ArrayList<>();
        this.warehouses = new ArrayList<>();
    }


}
