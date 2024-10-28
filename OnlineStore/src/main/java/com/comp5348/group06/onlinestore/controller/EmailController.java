package com.comp5348.group06.onlinestore.controller;

import com.comp5348.group06.onlinestore.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/emails")
public class EmailController {
    private final EmailService emailService;

    @Autowired
    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    public static class EmailRequest {
        public Long emailId;
        public String senderEmail;
        public String recipientEmail;
        public String subject;
        public String body;
    }

    public static class EmailResponse {
        public Long emailId;
        public Long externalId;
        public String emailStatus;
    }

}
