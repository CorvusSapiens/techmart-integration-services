package com.comp5348.group06.Email.controller;

import com.comp5348.group06.Email.dto.EmailRequest;
import com.comp5348.group06.Email.service.EmailService;
import com.comp5348.group06.Email.status.EmailEnum;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/email")
public class EmailController {
//    private final EmailService emailService;
//
//    public EmailController(EmailService emailService) {
//        this.emailService = emailService;
//    }
//
//    @PostMapping ("/customer/{customerId}/email/{emailAddress}")
//    public ResponseEntity<?> sendOrderFailureEmail(
//            @PathVariable Long customerId, @PathVariable String emailAddress,
//            @RequestParam String emailType) {
//        String emailStatus = EmailEnum.EmailStatus.FAILED.toString();
//        EmailRequest emailRequest = new EmailRequest(customerId, emailAddress, emailType, emailStatus);
//        emailService.sendOrderFailureEmail(emailRequest);
//        return ResponseEntity.ok(Map.of(
//                "Email Address", emailAddress,
//                "Email Type", emailType,
//                "Email Status", EmailEnum.EmailStatus.FAILED.toString()
//        ));
//    }
//
//    @PostMapping("/customer/{customerId}/email/{emailAddress}")
//    public ResponseEntity<?> sendDeliveryEmail(
//            @PathVariable Long customerId, @PathVariable String emailAddress,
//            @RequestParam String emailType, @RequestParam String emailStatus) {
//        EmailRequest emailRequest = new EmailRequest(customerId, emailAddress, emailType, emailStatus);
//        emailService.sendOrderFailureEmail(emailRequest);
//        return ResponseEntity.ok(Map.of(
//                "Email Address", emailAddress,
//                "Email Type", emailType,
//                "Email Status", emailStatus
//        ));
//    }
//
//    @PostMapping("/customer/{customerId}/email/{emailAddress}")
//    public ResponseEntity<?> sendRefundStatusEmail(
//            @PathVariable Long customerId, @PathVariable String emailAddress,
//            @RequestParam String emailType, @RequestParam String emailStatus) {
//        EmailRequest emailRequest = new EmailRequest(customerId, emailAddress, emailType, emailStatus);
//        emailService.sendOrderFailureEmail(emailRequest);
//        return ResponseEntity.ok(Map.of(
//                "Email Address", emailAddress,
//                "Email Type", emailType,
//                "Email Status", emailStatus
//        ));
//    }
}
