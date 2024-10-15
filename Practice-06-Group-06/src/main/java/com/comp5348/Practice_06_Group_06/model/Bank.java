package com.comp5348.Practice_06_Group_06.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Bank {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private long bankId;

    @Column(nullable = false)
    private Double balance;

    @OneToOne(mappedBy = "customerAccount")
    private Customer customer;

    @OneToOne(mappedBy = "storeAccount")
    private Store store;

    public Bank(Customer customer, Double balance){
        this.customer = customer;
        this.balance = balance;
    }

    public Bank(Store store, Double balance){
        this.store = store;
        this.balance = balance;
    }
}
