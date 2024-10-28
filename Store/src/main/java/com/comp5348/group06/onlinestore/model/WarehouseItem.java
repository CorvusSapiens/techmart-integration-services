package com.comp5348.group06.onlinestore.model;

/*
Store warehouse item information
 */
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"warehouse_id", "item_id"})})
public class WarehouseItem {
    @Id
    @GeneratedValue
    private long warehouseItemId;

    @Version
    private int version;

    @ManyToOne
    @JoinColumn(name = "warehouse_id", referencedColumnName = "warehouseId", nullable = false)
    private Warehouse warehouse;

    @ManyToOne
    @JoinColumn(name = "item_id", referencedColumnName = "itemId", nullable = false)
    private Item item;

    @Setter
    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    //constructor
    public WarehouseItem(Warehouse warehouse, Item item, Integer stock){
        this.warehouse = warehouse;
        this.item = item;
        this.stock = stock;
    }

    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
