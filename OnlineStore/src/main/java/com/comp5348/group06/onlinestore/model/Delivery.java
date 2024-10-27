package com.comp5348.group06.onlinestore.model;

/*
Store all delivery information
 */
import com.comp5348.group06.onlinestore.status.DeliveryEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Entity
public class Delivery {
    @Id
    @GeneratedValue
    private long deliveryId;

    @Column
    private long externalDeliveryId; //update when external service send confrimation

    @Version
    private int version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryEnum.DeliveryStatus deliveryStatus;

    @ManyToOne
    @JoinColumn(name = "order_id", referencedColumnName = "orderId",nullable = false)
    private CustomerOrder customerOrder;

    @ManyToOne
    @JoinColumn(name = "warehouse_id", referencedColumnName = "warehouseId", nullable = false)
    private Warehouse warehouse;

    @Column(nullable = false)
    private int deliveryAmount;

    @Column(nullable = false)
    private String deliveryAddress;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    //constructors
    public Delivery(CustomerOrder customerOrder, int deliveryAmount, Warehouse warehouse){
        this.customerOrder = customerOrder;
        this.deliveryAmount = deliveryAmount;
        this.warehouse = warehouse;
        this.deliveryAddress = customerOrder.getShippingAddress();
    }

    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        this.deliveryStatus = DeliveryEnum.DeliveryStatus.HOLD;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
