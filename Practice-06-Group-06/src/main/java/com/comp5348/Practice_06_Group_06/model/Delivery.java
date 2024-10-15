package com.comp5348.Practice_06_Group_06.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
@Entity
@Setter
public class Delivery {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private long deliveryId;

    @Column(nullable = false)
    private String deliveryStatus;

    @Column(nullable = false)
    private LocalDate deliveryDate;

    @OneToOne(mappedBy = "delivery")
    private Order order;

    public Delivery(String deliveryStatus){
        this.deliveryStatus = deliveryStatus;
        this.deliveryDate = LocalDate.now();
        this.order = getOrder();
    }
}
