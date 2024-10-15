package com.comp5348.Practice_06_Group_06.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;

@Getter
//@NoArgsConstructor
@Entity
public class Customer {
    @Id
    @GeneratedValue
    private long customerId;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @OneToMany(mappedBy = "customer")
    private Collection<Order> orders;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id", referencedColumnName = "id")
    private Bank account;

    public Customer(String username, String password){
        this.username = username;
        this.password = password;
        this.orders = new ArrayList<>();
        this.account = new Bank(this, 10000.0);
    }

    public Customer(){
        this.username = "customer";
        this.password = "COMP5348";
        this.orders = new ArrayList<>();
        this.account = new Bank(this, 10000.0);
    }

    public void setAccount(Bank account){
        this.account = account;
    }
}
