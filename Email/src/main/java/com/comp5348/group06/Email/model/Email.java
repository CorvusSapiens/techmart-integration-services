package com.comp5348.group06.Email.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.comp5348.group06.Email.status.EmailEnum;

import java.time.LocalDateTime;

@Data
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

    public Email(String subject, String body){
        this.subject = subject;
        this.body = body;
    }

    public Email(String senderEmail, String recipientEmail, String subject, String body){
        this.senderEmail = senderEmail;
        this.recipientEmail = recipientEmail;
        this.subject = subject;
        this.body = body;
    }

        this.emailStatus = EmailEnum.EmailStatus.PENDING;
    }

    public Email(String senderEmail, String recipientEmail, String subject, String body, EmailEnum.EmailStatus emailStatus){
        this.senderEmail = senderEmail;
        this.recipientEmail = recipientEmail;
        this.subject = subject;
        this.body = body;
        this.emailStatus = emailStatus;
    }


    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
