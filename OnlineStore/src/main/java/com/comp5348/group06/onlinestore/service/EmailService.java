package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.Config.*;
import com.comp5348.group06.onlinestore.controller.DeliveryController;
import com.comp5348.group06.onlinestore.controller.EmailController;
import com.comp5348.group06.onlinestore.controller.OrderController;
import com.comp5348.group06.onlinestore.controller.PaymentController;
import com.comp5348.group06.onlinestore.dto.EmailDTO;
import com.comp5348.group06.onlinestore.dto.ItemDTO;
import com.comp5348.group06.onlinestore.errors.InvalidEmailStatusException;
import com.comp5348.group06.onlinestore.model.Delivery;
import com.comp5348.group06.onlinestore.model.Email;
import com.comp5348.group06.onlinestore.model.Order;
import com.comp5348.group06.onlinestore.model.Payment;
import com.comp5348.group06.onlinestore.repository.DeliveryRepository;
import com.comp5348.group06.onlinestore.repository.EmailRepository;
import com.comp5348.group06.onlinestore.repository.OrderRepository;
import com.comp5348.group06.onlinestore.repository.PaymentRepository;
import com.comp5348.group06.onlinestore.status.EmailEnum;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final EmailRepository emailRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ObjectMapper objectMapper;
    private RabbitTemplate rabbitTemplate;

    public EmailService(EmailRepository emailRepository, OrderRepository orderRepository, DeliveryRepository deliveryRepository, PaymentRepository paymentRepository, ObjectMapper objectMapper, RabbitTemplate rabbitTemplate){
        this.emailRepository = emailRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public EmailDTO createEmail (long orderId, EmailEnum.EmailType subject, String body){
        Order order = orderRepository.getReferenceById(orderId);
        String subjectS = String.valueOf(subject);
        Email email = new Email(order,subjectS,body);
        email = emailRepository.save(email);
        sendEmail(email.getEmailId());
        return new EmailDTO(email);
    }

    @Transactional
    public EmailDTO updateEmailId (long emailId, long externalId){
        Email email = emailRepository.getReferenceById(emailId);
        email.setExternalEmailId(externalId);
        email.setEmailStatus(EmailEnum.EmailStatus.PENDING);
        return new EmailDTO(emailRepository.save(email));
    }

    @Transactional
    public EmailDTO updateEmailStatus (long emailId, EmailEnum.EmailStatus emailStatus){
        Email email = emailRepository.getReferenceById(emailId);
        email.setEmailStatus(emailStatus);
        return new EmailDTO(emailRepository.save(email));
    }

    @Transactional
    public void sendEmail(long emailId) {
        EmailController.EmailRequest emailRequest = new EmailController.EmailRequest();
        Email email = emailRepository.getReferenceById(emailId);
        emailRequest.emailId = emailId;
        emailRequest.senderEmail = email.getSenderEmail();
        emailRequest.recipientEmail = email.getRecipientEmail();
        emailRequest.subject = email.getSubject();
        emailRequest.body = email.getBody();
        rabbitTemplate.convertAndSend(RabbitEmailConfig.EMAIL_EXCHANGE, RabbitEmailConfig.EMAIL_ROUTING_KEY, emailRequest);
    }

    // sendOrderFailureEmail
    @Transactional
    @RabbitListener(queues = RabbitOrderStatusConfig.ORDER_QUEUE)
    public void sendOrderFailureEmail(String message) {
        try {
            OrderController.OrderStatusMessage statusMessage = objectMapper.readValue(message, OrderController.OrderStatusMessage.class);
            Order order = orderRepository.getReferenceById(statusMessage.orderId);
            Payment payment = order.getPayment();
            String status = String.valueOf(statusMessage.orderStatus);
            if( ("FAILED".equalsIgnoreCase(status))) {
                String body = "Dear customer, We regret to inform you that your order has failed.";
                createEmail(order.getOrderId(), EmailEnum.EmailType.ORDER_FAILED, body);
            }
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to OrderStatusMessage", e);
        }
    }

    // sendOrderFailureEmail
    @Transactional
    @RabbitListener(queues = RabbitDeliveryStatusConfig.DELIVERY_STATUS_QUEUE)
    public void sendDeliveryEmail(String message) {
        try {
            DeliveryController.DeliveryStatusMessage statusMessage = objectMapper.readValue(message, DeliveryController.DeliveryStatusMessage.class);
            String status = String.valueOf(statusMessage.deliveryStatus);
            String body = String.format("Dear customer, your package has been %s.", status);
            createEmail(statusMessage.orderId, EmailEnum.EmailType.DELIVERY_STATUS, body);
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to DeliveryStatusMessage", e);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitEmailResponseConfig.EMAIL_RESPONSE_QUEUE)
    public void receiveUpdateEmailStatus(String message) {
        try {
            EmailController.EmailResponse statusMessage = objectMapper.readValue(message, EmailController.EmailResponse.class);
            Email email = emailRepository.getReferenceById(statusMessage.emailId);
            String status = String.valueOf(statusMessage.emailStatus);
            if("PENDING".equalsIgnoreCase(status)){
                if(email.getEmailStatus() == EmailEnum.EmailStatus.REQUESTED) {
                    updateEmailId(statusMessage.emailId,statusMessage.externalId);
                }
                throw new InvalidEmailStatusException();
            } else if ("SENT".equalsIgnoreCase(status)) {
                if(email.getEmailStatus() == EmailEnum.EmailStatus.PENDING) {
                    updateEmailStatus(statusMessage.emailId, EmailEnum.EmailStatus.SENT);
                }
                throw new InvalidEmailStatusException();
            } else {
                updateEmailStatus(statusMessage.emailId, EmailEnum.EmailStatus.FAILED);
            }
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to RefundResponse", e);
        }
    }
}
