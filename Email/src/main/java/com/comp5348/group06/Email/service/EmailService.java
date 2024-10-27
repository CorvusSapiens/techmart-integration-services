package com.comp5348.group06.Email.service;

import com.comp5348.group06.Email.client.EmailFromStoreClient;
import com.comp5348.group06.Email.dto.EmailRequest;
import com.comp5348.group06.Email.model.Email;
import com.comp5348.group06.Email.repository.EmailRepository;
import com.comp5348.group06.Email.status.EmailEnum;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final EmailRepository emailRepository;
    private final EmailFromStoreClient emailFromStoreClient;

    @Autowired
    public EmailService(EmailRepository emailRepository, EmailFromStoreClient emailFromStoreClient){
        this.emailRepository = emailRepository;
        this.emailFromStoreClient = emailFromStoreClient;
    }

    @RabbitListener(queues = "${rabbitmq.queue.emailRequest}")
    public EmailRequest emailToCustomer(EmailRequest emailRequest){
        Long customerId = emailRequest.getCustomerId();
        String emailAddress = emailRequest.getEmailAddress();
        String emailType = emailRequest.getEmailType();
        String emailStatus = emailRequest.getEmailStatus();

        return new EmailRequest(customerId, emailAddress, emailType, emailStatus);
    }

    @Retry(name = "emailService", fallbackMethod = "handleRetryFailure")
    public void storeToCustomer(EmailRequest emailRequest){
        try {
            Long customerId = emailRequest.getCustomerId();
            String emailAddress = emailRequest.getEmailAddress();
            String emailType = emailRequest.getEmailType();
            String emailStatus = emailRequest.getEmailStatus();
            emailFromStoreClient.storeToCustomerEmail(customerId, emailAddress, emailType, emailStatus);
        } catch (Exception e) {
            handleRetryFailure(emailRequest, e);
        }
    }

    public void handleRetryFailure(EmailRequest emailRequest, Throwable throwable){
        Long customerId = emailRequest.getCustomerId();

        String errorMessage = String.format("Fallback: Unable to send email for customer %d. Error: %s",
                customerId, throwable.getMessage());
        System.err.println(errorMessage);
    }

    @Transactional
    public void sendOrderFailureEmail(EmailRequest emailRequest) {
        storeToCustomer(emailRequest);
        EmailRequest emailRequestPrint = emailToCustomer(emailRequest);

        Long customerId = emailRequestPrint.getCustomerId();
        String emailAddress = emailRequest.getEmailAddress();
        String emailStatus = EmailEnum.EmailStatus.FAILED.toString();

        System.out.println("[Order Failure] Sent email to customer with ID: " + customerId +
                ", email address: " + emailAddress +
                ", email status: " + emailStatus);
    }

    @Transactional
    public void sendDeliveryEmail(EmailRequest emailRequest) {

        storeToCustomer(emailRequest);
        EmailRequest emailRequestPrint = emailToCustomer(emailRequest);

        Long customerId = emailRequestPrint.getCustomerId();
        String emailAddress = emailRequest.getEmailAddress();
        String emailType = EmailEnum.EmailType.DELIVERY.toString();
        String emailStatus = emailRequest.getEmailStatus();

        System.out.println("[Delivery Notification] Sent email to customer with ID: " + customerId +
                ", email address: " + emailAddress +
                ", delivery status: " + emailType + emailStatus);
    }

    @Transactional
    public void sendRefundStatusEmail(EmailRequest emailRequest) {
        storeToCustomer(emailRequest);
        EmailRequest emailRequestPrint = emailToCustomer(emailRequest);

        Long customerId = emailRequestPrint.getCustomerId();
        String emailAddress = emailRequest.getEmailAddress();
        String emailType = EmailEnum.EmailType.REFUND.toString();
        String emailStatus = emailRequest.getEmailStatus();

        System.out.println("[Refund Status] Sent email to customer with ID: " + customerId +
                ", email address: " + emailAddress +
                ", payment status: " + emailType + emailStatus);
    }
}