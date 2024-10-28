package com.comp5348.group06.Bank.service;

import com.comp5348.group06.Bank.client.StoreFeignClient;
import com.comp5348.group06.Bank.dto.PaymentRequest;
import com.comp5348.group06.Bank.dto.PaymentResponse;
import com.comp5348.group06.Bank.errors.InsufficientBalanceException;
import com.comp5348.group06.Bank.errors.NegativeTransferAmountException;
import com.comp5348.group06.Bank.errors.PaymentMethodsException;
import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.TransactionRecord;
import com.comp5348.group06.Bank.repository.AccountRepository;
import com.comp5348.group06.Bank.repository.TransactionRecordRepository;
import com.comp5348.group06.Bank.status.TransactionEnum;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import jakarta.persistence.OptimisticLockException;

import java.math.BigDecimal;

@Service
public class PaymentService {
    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public PaymentService(AccountRepository accountRepository, TransactionRecordRepository transactionRecordRepository, RabbitTemplate rabbitTemplate) {
        this.accountRepository = accountRepository;
        this.transactionRecordRepository = transactionRecordRepository;
        this.rabbitTemplate = rabbitTemplate;
    }


    @CircuitBreaker(name = "paymentCircuitBreaker", fallbackMethod = "fallbackProcessPayment")
    @Transactional
    public void processPayment(PaymentRequest paymentRequest) {

        Account customerAccount = accountRepository.findByAccountNumber("12345678");
        Account storeAccount = accountRepository.findByAccountNumber("87654321");

        Long paymentId = paymentRequest.getPaymentId();
        BigDecimal amount = paymentRequest.getAmount();

        TransactionEnum.TransactionType transactionType = TransactionEnum.TransactionType.PAYMENT;
        TransactionEnum.PaymentStatus paymentStatus = TransactionEnum.PaymentStatus.PENDING;
        Long externalId_pending = savePaymentRecord(amount, transactionType, paymentStatus);

        PaymentResponse response = createPaymentResponse(paymentId, externalId_pending,
                paymentStatus.toString(), null);

        sendResponseToStore(response);

        validateTransaction(paymentRequest, amount);

        transferAmountWithRetry(customerAccount, storeAccount, amount, 5);

        Long externalId_completed = savePaymentRecord(amount, transactionType, TransactionEnum.PaymentStatus.COMPLETED);

        response = createPaymentResponse(paymentId, externalId_completed,
                TransactionEnum.TransactionStatus.COMPLETED.toString(), null);

        sendResponseToStore(response);
    }

    public ResponseEntity<String> fallbackProcessPayment(PaymentRequest paymentRequest, Throwable throwable) {
        System.out.println("Fallback: Payment processing failed. Reason: " + throwable.getMessage());
        return ResponseEntity.status(503).body(
                "Service temporarily unavailable for payment " + paymentRequest.getPaymentId() +" . Please try again later.");
    }

    private void sendResponseToStore(PaymentResponse response) {
        String routingKey = "payment.status.update";
        rabbitTemplate.convertAndSend(routingKey, response);
        System.out.println("Payment response sent to store: " + response);
    }

    private void validateTransaction(PaymentRequest request, BigDecimal amount)
            throws InsufficientBalanceException, NegativeTransferAmountException, PaymentMethodsException {

        String message = "";
        if (amount.compareTo(BigDecimal.valueOf(0.01)) <= 0) {
            message = new NegativeTransferAmountException().toString();
            handlePaymentError(request, amount, message);
            throw new NegativeTransferAmountException();
        }

        Account paymentAccount = accountRepository.findByAccountNumber(request.getCardCustomer().toString());

        if(paymentAccount.getAccountNumber().equals("12345678")){
            if (paymentAccount.getPaymentMethods() != TransactionEnum.PaymentMethods.CREDIT_CARD) {
                message = new PaymentMethodsException().toString();
                handlePaymentError(request, amount, message);
                throw new PaymentMethodsException();
            }

            if (paymentAccount.getBalance().compareTo(amount) < 0) {
                message = new InsufficientBalanceException().toString();
                handlePaymentError(request, amount, message);
                throw new InsufficientBalanceException();
            }
        }
    }

    public void transferAmount(Account customerAccount, Account storeAccount, BigDecimal amount) {
        try {
            customerAccount.setBalance(customerAccount.getBalance().subtract(amount));
            storeAccount.setBalance(storeAccount.getBalance().add(amount));
        } catch (OptimisticLockException e){
            System.out.println("Optimistic lock exception occurred, retrying...");

            throw e;
        }
    }

    public void transferAmountWithRetry(Account customerAccount, Account storeAccount, BigDecimal amount, int retryCount) {
        for (int i = 0; i < retryCount; i++) {
            try {
                transferAmount(customerAccount, storeAccount, amount);
                return;
            } catch (OptimisticLockException e) {
                System.out.println("Retry " + (i + 1) + " due to optimistic lock conflict...");
            }
        }
        throw new IllegalStateException("Failed to transfer amount after " + retryCount + " retries");
    }


    private PaymentResponse createPaymentResponse(Long paymentId, Long externalId,
                                                  String paymentStatus, String failureReason) {
        PaymentResponse response = new PaymentResponse(paymentId, externalId, paymentStatus, failureReason);
        response.setPaymentId(paymentId);
        response.setExternalId(externalId);
        response.setPaymentStatus(paymentStatus);
        response.setFailureReason(failureReason);
        return response;
    }

    private void handlePaymentError(PaymentRequest request, BigDecimal amount, String message) {
        TransactionEnum.TransactionType transactionType = TransactionEnum.TransactionType.PAYMENT;
        TransactionEnum.PaymentStatus paymenetStatus = TransactionEnum.PaymentStatus.ERROR;

        Long paymentId = request.getPaymentId();
        Long externalId_error = savePaymentRecord(amount, transactionType, paymenetStatus);
        String paymentStatus = paymenetStatus.toString();

        PaymentResponse response = createPaymentResponse(paymentId, externalId_error,
                paymentStatus, message);

        sendResponseToStore(response);

    }

    private Long savePaymentRecord(BigDecimal amount, TransactionEnum.TransactionType transactionType,
                                       TransactionEnum.PaymentStatus paymentStatus) {
        TransactionRecord transactionRecord = new TransactionRecord(
                amount, transactionType, paymentStatus);
        transactionRecordRepository.save(transactionRecord);
        return transactionRecord.getTransactionRecordId();
    }


}
