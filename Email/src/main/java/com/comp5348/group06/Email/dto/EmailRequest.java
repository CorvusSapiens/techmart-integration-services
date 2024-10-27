package com.comp5348.group06.Email.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailRequest implements Serializable {
    private Long customerId;
    private String emailAddress;
    private String emailType;
    private String emailStatus;

    public EmailRequest(Long customerId, String emailAddress, String emailType, String emailStatus){
        this.customerId = customerId;
        this.emailAddress = emailAddress;
        this.emailType = emailType;
        this.emailStatus = emailStatus;
    }
}
