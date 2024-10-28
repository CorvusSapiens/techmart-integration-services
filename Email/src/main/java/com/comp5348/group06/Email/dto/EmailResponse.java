package com.comp5348.group06.Email.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailResponse {
    private Long emailId;
    private Long externalId;
    private String emailStatus;
    public EmailResponse(Long emailId, Long externalId, String emailStatus){
        this.emailId = emailId;
        this.externalId = externalId;
        this.emailStatus = emailStatus;
    }
}
