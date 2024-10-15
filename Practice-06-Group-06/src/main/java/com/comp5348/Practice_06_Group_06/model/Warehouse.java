package com.comp5348.Practice_06_Group_06.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;

@Getter
@NoArgsConstructor
@Entity
public class Warehouse {
    @Id
    @GeneratedValue
    private long warehouseId;

    @Column(nullable = false)
    private Integer itemAmount;

    @OneToMany(mappedBy = "warehouse")
    private Collection<Item> items;

    public Warehouse(Integer itemAmount, Item item){
        this.itemAmount = itemAmount;
        this.items = new ArrayList<>();
    }
}
