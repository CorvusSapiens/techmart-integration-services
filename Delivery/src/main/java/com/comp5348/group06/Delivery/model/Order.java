package com.comp5348.group06.Delivery.model;

import com.comp5348.group06.Delivery.dto.SingleDeliveryRequest;
import com.comp5348.group06.Delivery.status.DeliveryStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Data
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue
    private long orderId;

    @Version
    private int version;

    @ManyToOne
    @JoinColumn(name = "customer_id", referencedColumnName = "customerId", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus deliveryStatus;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column
    private String cancellationReason;

//    @ElementCollection
//    @CollectionTable(name = "order_deliveryId", joinColumns = @JoinColumn(name = "order_id"))
//    @Column(name = "deliveryId")
//    private Collection<String> deliveryId;

    @ElementCollection
    @CollectionTable(name = "order_warehouses", joinColumns = @JoinColumn(name = "order_id", referencedColumnName = "orderId"))
    @Column(name = "warehouse")
    private Collection<String> warehouseName;

    //constructor
    public Order(Customer customer, String shippingAddress, DeliveryStatus deliveryStatus) {
        this.customer = customer;
        this.shippingAddress = shippingAddress;
        this.deliveryStatus = deliveryStatus;
    }

    public Order(Collection<String> warehouseName, DeliveryStatus deliveryStatus) {
        this.warehouseName = warehouseName;
        this.deliveryStatus = deliveryStatus;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        this.deliveryStatus = DeliveryStatus.RECEIVED;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}