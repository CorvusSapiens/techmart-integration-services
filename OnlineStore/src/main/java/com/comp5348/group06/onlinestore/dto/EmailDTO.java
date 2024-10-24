package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.Email;
import com.comp5348.group06.onlinestore.status.EmailEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailDTO {
    private long emailId;
    private long externalEmailId;
    private long orderId;
    private String senderEmail;
    private String recipientEmail;
    private String subject;
    private String body;
    private EmailEnum.EmailType emailType;
    private EmailEnum.EmailStatus emailStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public EmailDTO(Email emailEntity) {
        this.emailId = emailEntity.getEmailId();
        this.externalEmailId = emailEntity.getExternalEmailId();
        this.orderId = emailEntity.getOrder() .getOrderId();
        this.senderEmail = emailEntity.getSenderEmail();
        this.recipientEmail = emailEntity.getRecipientEmail();
        this.subject = emailEntity.getSubject();
        this.body = emailEntity.getBody();
        this.emailType = emailEntity.getEmailType();
        this.emailStatus = emailEntity.getEmailStatus();
        this.createdAt = emailEntity.getCreatedAt();
        this.updatedAt = emailEntity.getUpdatedAt();
    }
}
