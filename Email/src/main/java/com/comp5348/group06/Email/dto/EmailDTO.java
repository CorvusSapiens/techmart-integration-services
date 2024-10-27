package com.comp5348.group06.Email.dto;

import com.comp5348.group06.Email.model.Email;
import com.comp5348.group06.Email.status.EmailEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailDTO {
    private Long emailId;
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
