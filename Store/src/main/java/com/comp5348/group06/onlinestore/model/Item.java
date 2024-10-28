package com.comp5348.group06.onlinestore.model;

/*
Store shopping item information
 */
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Item {
    @Id
    @GeneratedValue
    private Long itemId;

    @Version
    private int version;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private String imageUrl;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private Double salePrice;

    @Column(nullable = false)
    private int totalStock; //TODO: calculated automatically by adding all warehouse items

    @OneToMany(mappedBy = "item")
    private Collection<CustomerOrder> customerOrders = new ArrayList<>();

    @OneToMany(mappedBy = "item")
    private Collection<WarehouseItem> warehouseItems = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Item(String name, String category, Double salePrice, String description, String imageUrl){
        this.name = name;
        this.category = category;
        this.price = salePrice/0.8;
        this.salePrice = salePrice;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
