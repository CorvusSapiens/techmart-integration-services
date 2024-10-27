package com.comp5348.group06.onlinestore.controller;

import com.comp5348.group06.onlinestore.client.BankClient;
import com.comp5348.group06.onlinestore.dto.PaymentDTO;
import com.comp5348.group06.onlinestore.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final BankClient bankClient;


    @Autowired
    public PaymentController(PaymentService paymentService, BankClient bankClient) {
        this.paymentService = paymentService;
        this.bankClient = bankClient;
    }

    @PostMapping("/order/{orderId}")
    public ResponseEntity createPayment(@PathVariable long orderId) {
        PaymentDTO paymentDTO = paymentService.createPayment(orderId);
        PaymentRequest request = new PaymentRequest();
        request.paymentId = paymentDTO.getPaymentId();
        request.cardCustomer = paymentDTO.getCardNumber();
        request.cardStore = paymentDTO.getCardStore();
        request.amount = paymentDTO.getAmount();
        sendPaymentRequest(request);
        return ResponseEntity.status(201).body(paymentDTO);
    }

    @PostMapping("/request")
    public PaymentResponse sendPaymentRequest(@RequestBody PaymentRequest request) {
        return bankClient.sendPaymentRequest(request);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<PaymentDTO>> getPaymentsByCustomer(@PathVariable Long customerId) {
        List<PaymentDTO> payments = paymentService.findAllPaymentsByCustomer(customerId);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/customer/{customerId}/{paymentId}")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long paymentId, @PathVariable Long customerId) {
        PaymentDTO paymentDTO = paymentService.findOnePayment(paymentId, customerId);
        return ResponseEntity.ok(paymentDTO);
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<PaymentDTO> requestRefund(@PathVariable Long paymentId) {
        PaymentDTO paymentDTO = paymentService.refundRequest(paymentId);
        return ResponseEntity.ok(paymentDTO);
    }

    public static class PaymentRequest {
        public long paymentId;
        public int cardCustomer;
        public int cardStore;
        public BigDecimal amount;
    }

    public static class PaymentResponse {
        public long paymentId;
        public long externalId;
        public String paymentStatus;
        public String failureReason;
    }

    public static class RefundResponse {
        public long paymentId;
        public long externalId;
        public String refundStatus;
    }

    public static class RefundRequest {
        public long paymentId;
        public int cardCustomer;
        public int cardStore;
        public BigDecimal amount;
    }

    public static class PaymentStatusMessage {
        public long paymentId;
        public String paymentStatus;
    }

}
