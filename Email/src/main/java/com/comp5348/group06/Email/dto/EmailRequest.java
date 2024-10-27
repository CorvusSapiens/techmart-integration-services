package com.comp5348.group06.Email.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailRequest implements Serializable {
    private Long emailId;
    private String senderEmail;
    private String recipientEmail;
    private String subject;
    private String body;

    public EmailRequest(Long emailId, String senderEmail, String recipientEmail, String subject, String body){
        this.emailId = emailId;
        this.senderEmail = senderEmail;
        this.recipientEmail = recipientEmail;
        this.subject = subject;
        this.body = body;
    }
}
