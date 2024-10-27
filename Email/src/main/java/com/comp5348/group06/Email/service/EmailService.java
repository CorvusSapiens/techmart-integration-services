package com.comp5348.group06.Email.service;

import com.comp5348.group06.Email.client.EmailFromStoreClient;
import com.comp5348.group06.Email.config.RabbitDeliveryStatusConfig;
import com.comp5348.group06.Email.config.RabbitEmailResponseConfig;
import com.comp5348.group06.Email.config.RabbitOrderStatusConfig;
import com.comp5348.group06.Email.dto.EmailRequest;
import com.comp5348.group06.Email.dto.EmailResponse;
import com.comp5348.group06.Email.model.Email;
import com.comp5348.group06.Email.repository.EmailRepository;
import com.comp5348.group06.Email.status.EmailEnum;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class EmailService {
    private final EmailRepository emailRepository;

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public EmailService(EmailRepository emailRepository, RabbitTemplate rabbitTemplate){
        this.emailRepository = emailRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Retry(name = "emailService", fallbackMethod = "handleRetryFailure")
    @RabbitListener(queues = "email.queue")
    public void storeToEmail(EmailRequest emailRequest){

        processEmail(emailRequest);
    }

    public void handleRetryFailure(EmailRequest emailRequest, Throwable throwable){

        String errorMessage = String.format("Fallback: Unable to send email for sender %s. Error: %s",
                emailRequest.getSenderEmail(), throwable.getMessage());
        System.err.println(errorMessage);

        EmailResponse emailResponse = new EmailResponse(emailRequest.getEmailId(), null, EmailEnum.EmailStatus.FAILED.toString());
        sendEmailBasedOnSubject(emailRequest, emailResponse);
    }

    public void processEmail(EmailRequest emailRequest) {
        Long emailId = emailRequest.getEmailId();
        Long externalId_pending = saveEmailRecord(emailRequest);

        EmailResponse pendingResponse = createEmailResponse(emailId, externalId_pending, EmailEnum.EmailStatus.PENDING.toString());

        sendEmailBasedOnSubject(emailRequest, pendingResponse);

        Long externalId_sent = saveEmailRecord(emailRequest);
        EmailResponse sentResponse = createEmailResponse(emailId, externalId_sent, EmailEnum.EmailStatus.SENT.toString());

        sendEmailBasedOnSubject(emailRequest, sentResponse);
    }

    private void sendEmailBasedOnSubject(EmailRequest emailRequest, EmailResponse emailResponse) {
        switch (emailRequest.getSubject()) {
            case "Order Failure":
                sendOrderFailureEmail(emailRequest, emailResponse);
                break;
            case "Delivery Notification":
                sendDeliveryEmail(emailRequest, emailResponse);
                break;
            case "Refund Status":
                sendRefundStatusEmail(emailRequest, emailResponse);
                break;
            default:
                System.err.println("Unknown email subject: " + emailRequest.getSubject());
        }
    }

    private Long saveEmailRecord(EmailRequest emailRequest){
        Email email = new Email(emailRequest.getSenderEmail(), emailRequest.getRecipientEmail(), emailRequest.getSubject(), emailRequest.getBody());
        emailRepository.save(email);
        return email.getEmailId();
    }

    private EmailResponse createEmailResponse(Long emailId, Long externalId, String emailStatus){
        return new EmailResponse(emailId, externalId, emailStatus);
    }

    public void sendOrderFailureEmail(EmailRequest emailRequest, EmailResponse emailResponse) {
        String routingKey = RabbitOrderStatusConfig.ORDER_ROUTING_KEY;
        rabbitTemplate.convertAndSend(routingKey, emailResponse);
        System.out.println("[Order Failure] Sent email to address: " + emailRequest.getRecipientEmail() +
                ", email status: " + emailResponse.getEmailStatus());
    }

    public void sendDeliveryEmail(EmailRequest emailRequest, EmailResponse emailResponse) {
        String routingKey = RabbitDeliveryStatusConfig.DELIVERY_STATUS_ROUTING_KEY;
        rabbitTemplate.convertAndSend(routingKey, emailResponse);

        System.out.println("[Delivery Notification] Sent email to address: " + emailRequest.getRecipientEmail() +
                ", email status: " + emailResponse.getEmailStatus());
    }

    public void sendRefundStatusEmail(EmailRequest emailRequest, EmailResponse emailResponse) {
        String routingKey = RabbitEmailResponseConfig.EMAIL_RESPONSE_ROUTING_KEY;
        rabbitTemplate.convertAndSend(routingKey, emailResponse);
        System.out.println("[Refund Status] Sent email to address: " + emailRequest.getRecipientEmail() +
                ", email status: " + emailResponse.getEmailStatus());
    }
}