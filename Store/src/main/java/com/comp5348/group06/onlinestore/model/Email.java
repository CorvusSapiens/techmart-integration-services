package com.comp5348.group06.onlinestore.model;

/*
Store email notification information
 */
import com.comp5348.group06.onlinestore.status.EmailEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Entity
public class Email {
    @Id
    @GeneratedValue
    private long emailId;

    @Column
    private long externalEmailId; //update when external service send confrimation

    @Version
    private int version;

    @ManyToOne
    @JoinColumn(name = "order_id", referencedColumnName = "orderId", nullable = false)
    private CustomerOrder customerOrder;

    @Column(nullable = false)
    private String senderEmail = "ExcellentGoodsShop@success.com";

    @Column(nullable = false)
    private String recipientEmail;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmailEnum.EmailStatus emailStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Email(CustomerOrder customerOrder, String subject, String body){
        this.customerOrder = customerOrder;
        this.recipientEmail = customerOrder.getCustomer().getEmailAddress();
        this.subject = subject;
        this.body = body;
    }

    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        this.emailStatus = EmailEnum.EmailStatus.REQUESTED;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
