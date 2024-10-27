package com.comp5348.group06.onlinestore.model;

/*
Store warehouse information
 */
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.comp5348.group06.onlinestore.status.WarehouseEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Setter
@Getter
@NoArgsConstructor
@Entity
public class Warehouse {
    @Id
    @GeneratedValue
    private long warehouseId;

    @Version
    private int version;

    @Column(nullable = false)
    private String warehouseName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WarehouseEnum.WarehouseStatus warehouseStatus;

    @Column(nullable = false)
    private String location; // city name

    @Column(nullable = false)
    private String address; // detail address

    @Column(nullable = false)
    private String contactNumber;

    @Column(nullable = false)
    private String emailAddress;

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL)
    @Column
    private Collection<WarehouseItem> warehouseItems = new ArrayList<>();

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL)
    @Column
    private Collection<Delivery> deliveries = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // constructor
    public Warehouse(String warehouseName, String location, String address,
                     String contactNumber, String emailAddress, Integer totalCapacity) {
        this.warehouseName = warehouseName;
        this.location = location;
        this.address = address;
        this.contactNumber = contactNumber;
        this.emailAddress = emailAddress;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    //methods
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.warehouseStatus = WarehouseEnum.WarehouseStatus.AVAILABLE;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
