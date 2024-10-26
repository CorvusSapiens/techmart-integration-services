package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.OrderDTO;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository, CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public PaymentDTO createPayment(int paymentMethodCode, long customerId, long orderId){
        if (paymentMethodCode != 1) {
            throw new InvalidPaymentMethodException();
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        Order order = orderRepository.findByOrderIdAndCustomer(orderId, customer)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        BigDecimal amount = order.getTotalPrice();
        Payment payment = new Payment(PaymentEnum.PaymentMethods.CREDIT_CARD, amount, order);
        payment = paymentRepository.save(payment);
        //TODO: send to external service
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
                .orElseThrow(() -> new OrderNotFoundException(paymentId));
        return new PaymentDTO(payment);
    }

    //TODO: update status

    @Transactional
    public PaymentDTO refundRequest(PaymentDTO paymentDTO) {
        Customer customer = customerRepository.findById(paymentDTO.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(paymentDTO.getCustomerId()));
        Order order = orderRepository.findByOrderIdAndCustomer(paymentDTO.getOrderId(), customer)
                .orElseThrow(() -> new OrderNotFoundException(paymentDTO.getOrderId()));
        Payment payment = paymentRepository.findByPaymentIdAndCustomer(paymentDTO.getPaymentId(), customer)
                .orElseThrow(() -> new OrderNotFoundException(paymentDTO.getPaymentId()));
        if(order.getOrderStatus() != OrderEnum.OrderStatus.CANCELLED) {
            throw new InvalidOrderStatusException();
        }
        payment.setPaymentStatus(PaymentEnum.PaymentStatus.REFUNDED);
        payment.setRefundStatus(PaymentEnum.RefundStatus.REQUESTED);
        //TODO: send refund request
        return new PaymentDTO(paymentRepository.save(payment));
    }
    @Transactional
    public PaymentDTO updatePaymentStatus(long paymentId, PaymentEnum.PaymentStatus paymentStatus){
        Payment payment = paymentRepository.getReferenceById(paymentId);
        payment.setPaymentStatus(paymentStatus);
        return new PaymentDTO(paymentRepository.save(payment));
    }
}
