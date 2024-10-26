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
    private Order order;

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
    private EmailEnum.EmailType emailType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmailEnum.EmailStatus emailStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Email(Order order,
                 String subject, String body, EmailEnum.EmailType emailType){
        this.order = order;
        this.recipientEmail = order.getCustomer().getEmailAddress();
        this.subject = subject;
        this.body = body;
        this.emailType = emailType;
        this.emailStatus = EmailEnum.EmailStatus.REQUESTED;
    }

    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        this.emailStatus = EmailEnum.EmailStatus.PENDING;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
