package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.Config.RabbitOrderStatusConfig;
import com.comp5348.group06.onlinestore.Config.RabbitPaymentConfig;
import com.comp5348.group06.onlinestore.Config.RabbitRefundConfig;
import com.comp5348.group06.onlinestore.Config.RabbitPaymentStatusConfig;
import com.comp5348.group06.onlinestore.client.BankClient;
import com.comp5348.group06.onlinestore.client.BankRefundClient;
import com.comp5348.group06.onlinestore.controller.DeliveryController;
import com.comp5348.group06.onlinestore.controller.OrderController;
import com.comp5348.group06.onlinestore.model.Delivery;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.comp5348.group06.onlinestore.controller.PaymentController;
import com.comp5348.group06.onlinestore.dto.PaymentDTO;
import com.comp5348.group06.onlinestore.errors.*;
import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.model.Order;
import com.comp5348.group06.onlinestore.model.Payment;
import com.comp5348.group06.onlinestore.repository.CustomerRepository;
import com.comp5348.group06.onlinestore.repository.OrderRepository;
import com.comp5348.group06.onlinestore.repository.PaymentRepository;
import com.comp5348.group06.onlinestore.status.OrderEnum;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper;
    private RabbitTemplate rabbitTemplate;

    private BankRefundClient bankRefundClient;

    public PaymentService(PaymentRepository paymentRepository, CustomerRepository customerRepository, OrderRepository orderRepository, ObjectMapper objectMapper, RabbitTemplate rabbitTemplate, BankClient bankClient, BankRefundClient bankRefundClient) {
        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.bankRefundClient = bankRefundClient;
    }

    @Transactional
    public PaymentDTO createPayment(long orderId){
        Order order = orderRepository.getReferenceById(orderId);
        BigDecimal amount = order.getTotalPrice();
        Payment payment = new Payment(order, amount);
        payment = paymentRepository.save(payment);
        return new PaymentDTO(payment);
    }

    @Transactional
    public List<PaymentDTO> findAllPaymentsByCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        List<Payment> payments = paymentRepository.findAllByCustomer(customer);
        if (payments.isEmpty()) {
            throw new RuntimeException("Could not find customer " + customerId + " or this customer has on payment");
        }
        ArrayList<PaymentDTO> paymentDTOS = new ArrayList<>();
        for (Payment payment : payments) {
            paymentDTOS.add(new PaymentDTO(payment));
        }
        return paymentDTOS;
    }

    @Transactional
    public PaymentDTO findOnePayment (Long paymentId, Long customerId){
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        Payment payment = paymentRepository.findByPaymentIdAndCustomer(paymentId, customer)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));
        return new PaymentDTO(payment);
    }

    //TODO: update status

    @Transactional
    public PaymentDTO refundRequest(long paymentId) {
        Payment payment = paymentRepository.getReferenceById(paymentId);
        Order order = payment.getOrder();
        if(order.getOrderStatus() == OrderEnum.OrderStatus.CANCELLED) {
            payment.setPaymentStatus(PaymentEnum.PaymentStatus.REFUND);
            payment.setRefundStatus(PaymentEnum.RefundStatus.REQUESTED);
            return new PaymentDTO(paymentRepository.save(payment));
        }
        throw new InvalidPaymentStatusException();
    }

    @Transactional
    public PaymentDTO updatePaymentId(long paymentId, long externalId){
        Payment payment = paymentRepository.getReferenceById(paymentId);
        if (payment.getPaymentStatus() == PaymentEnum.PaymentStatus.REQUESTED){
            payment.setExternalPaymentId(externalId);
            payment.setPaymentStatus(PaymentEnum.PaymentStatus.PENDING);
            return new PaymentDTO(paymentRepository.save(payment));
        }
        throw new InvalidPaymentStatusException();
    }

    @Transactional
    public PaymentDTO updatePaymentStatus(long paymentId, PaymentEnum.PaymentStatus paymentStatus){
        Payment payment = paymentRepository.getReferenceById(paymentId);
        if(payment.getPaymentStatus() == PaymentEnum.PaymentStatus.PENDING) {
            payment.setPaymentStatus(paymentStatus);
            return new PaymentDTO(paymentRepository.save(payment));
        }
        throw new InvalidPaymentStatusException();
    }
    @Transactional
    public PaymentDTO updateFailureStatus(long paymentId, PaymentEnum.PaymentStatus paymentStatus,String reason){
        Payment payment = paymentRepository.getReferenceById(paymentId);
        if(payment.getPaymentStatus() == PaymentEnum.PaymentStatus.PENDING) {
            payment.setPaymentStatus(paymentStatus);
            payment.setFailureReason(reason);
            return new PaymentDTO(paymentRepository.save(payment));
        }
        throw new InvalidPaymentStatusException();
    }

    @Transactional
    public PaymentDTO updateRefundStatus(long paymentId, PaymentEnum.RefundStatus refundStatus){
        Payment payment = paymentRepository.getReferenceById(paymentId);
        if(payment.getPaymentStatus() == PaymentEnum.PaymentStatus.COMPLETE) {
            payment.setRefundStatus(refundStatus);
            return new PaymentDTO(paymentRepository.save(payment));
        }
        throw new InvalidPaymentStatusException();
    }

    //RabbitMQ

    public void sendPaymentStatus(long paymentId, String status) {
        PaymentController.PaymentStatusMessage statusMessage = new PaymentController.PaymentStatusMessage();
        statusMessage.paymentId = paymentId;
        statusMessage.paymentStatus = status;
        String message = convertToJson(statusMessage);
        rabbitTemplate.convertAndSend(RabbitPaymentStatusConfig.PAYMENT_STATUS_EXCHANGE, RabbitPaymentStatusConfig.PAYMENT_STATUS_ROUTING_KEY, message);
    }

    private String convertToJson(PaymentController.PaymentStatusMessage statusMessage) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(statusMessage);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert PaymentResponse to JSON", e);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitPaymentConfig.PAYMENT_QUEUE)
    public void receivePaymentMessage(String message) {
        try {
            PaymentController.PaymentResponse paymentResponse = objectMapper.readValue(message, PaymentController.PaymentResponse.class);
            Payment payment = paymentRepository.getReferenceById(paymentResponse.paymentId);
            long paymentId = payment.getPaymentId();
            String status = String.valueOf(paymentResponse.paymentStatus);
            if ("PENDING".equalsIgnoreCase(status)) {
                updatePaymentId(paymentId, paymentResponse.externalId);
            } else if ("SUCCESS".equalsIgnoreCase(status)) {
                updatePaymentStatus(paymentId, PaymentEnum.PaymentStatus.COMPLETE);
            } else if ("FAILED".equalsIgnoreCase(status)) {
                updateFailureStatus(paymentId, PaymentEnum.PaymentStatus.FAILED, paymentResponse.failureReason);
            }else if ("REFUND".equalsIgnoreCase(status)){
                updatePaymentStatus(paymentId, PaymentEnum.PaymentStatus.REFUND);
            }
            sendPaymentStatus(paymentId, String.valueOf(payment.getPaymentStatus()));
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to PaymentResponse", e);
        }
    }

    //send refund request
    @Transactional
    @RabbitListener(queues = RabbitOrderStatusConfig.ORDER_QUEUE)
    public void receiveOrderStatusMessage(String message) {
        try {
            OrderController.OrderStatusMessage statusMessage = objectMapper.readValue(message, OrderController.OrderStatusMessage.class);
            Order order = orderRepository.getReferenceById(statusMessage.orderId);
            Payment payment = order.getPayment();
            String status = String.valueOf(statusMessage.orderStatus);
            if( ("FAILED".equalsIgnoreCase(status)) || ("CANCELLED".equalsIgnoreCase(status)) || ("FAILED".equalsIgnoreCase(status))){
                if((payment.getPaymentStatus() != PaymentEnum.PaymentStatus.REQUESTED)||(payment.getPaymentStatus() != PaymentEnum.PaymentStatus.PENDING)){
                    PaymentController.RefundRequest refundRequest = new PaymentController.RefundRequest();
                    refundRequest.paymentId = payment.getPaymentId();
                    refundRequest.cardCustomer = payment.getCardNumber();
                    refundRequest.cardStore = payment.getCardStore();
                    refundRequest.amount = payment.getAmount();
                    bankRefundClient.sendRefundRequest(refundRequest);
                }
            }
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to OrderStatusMessage", e);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitRefundConfig.REFUND_QUEUE)
    public void receiveRefundMessage(String message) {
        try {
            PaymentController.RefundResponse refundResponse = objectMapper.readValue(message, PaymentController.RefundResponse.class);
            Payment payment = paymentRepository.findByExternalPaymentId(refundResponse.externalId)
                    .orElseThrow(() -> new PaymentNotFoundException(refundResponse.externalId));
            long paymentId = payment.getPaymentId();
            if(payment.getPaymentStatus() != PaymentEnum.PaymentStatus.REFUND) {
                throw new InvalidPaymentStatusException();
            }
            String status = String.valueOf(refundResponse.refundStatus);
            if ("PENDING".equalsIgnoreCase(status)) {
                updateRefundStatus(paymentId, PaymentEnum.RefundStatus.PENDING);
            } else if ("SUCCESS".equalsIgnoreCase(status)) {
                updateRefundStatus(paymentId, PaymentEnum.RefundStatus.COMPLETE);
            } else if ("FAILED".equalsIgnoreCase(status)) {
                updateRefundStatus(paymentId, PaymentEnum.RefundStatus.FAILED);
            }
            sendPaymentStatus(paymentId, String.valueOf(payment.getPaymentStatus()));
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to RefundResponse", e);
        }
    }

}
