package com.comp5348.Practice_06_Group_06.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;

@Getter
//@NoArgsConstructor
@Entity
public class Store {
    @Id
    @GeneratedValue
    private long storeId;

    @Column(nullable = false)
    private String storeName;

    @OneToMany(mappedBy = "store")
    private Collection<Order> orders;

    @OneToMany(mappedBy = "store")
    private Collection<Item> items;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id", referencedColumnName = "id")
    private Bank account;

    public Store(String storeName){
        this.storeName = storeName;
        this.orders = new ArrayList<>();
        this.items = new ArrayList<>();
        this.account = new Bank(this, 10000.0);
    }

    public Store(){
        this.storeName = "66Store";
        this.orders = new ArrayList<>();
        this.items = new ArrayList<>();
        this.account = new Bank(this, 10000.0);
    }

}
