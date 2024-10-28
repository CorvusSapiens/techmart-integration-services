package com.comp5348.group06.Bank.service;

import com.comp5348.group06.Bank.dto.PaymentRequest;
import com.comp5348.group06.Bank.dto.PaymentResponse;
import com.comp5348.group06.Bank.dto.RefundRequest;
import com.comp5348.group06.Bank.dto.RefundResponse;
import com.comp5348.group06.Bank.errors.InsufficientBalanceException;
import com.comp5348.group06.Bank.errors.NegativeTransferAmountException;
import com.comp5348.group06.Bank.errors.PaymentMethodsException;
import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.TransactionRecord;
import com.comp5348.group06.Bank.repository.AccountRepository;
import com.comp5348.group06.Bank.repository.TransactionRecordRepository;
import com.comp5348.group06.Bank.status.TransactionEnum;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class RefundService {
    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public RefundService(AccountRepository accountRepository, TransactionRecordRepository transactionRecordRepository, RabbitTemplate rabbitTemplate) {
        this.accountRepository = accountRepository;
        this.transactionRecordRepository = transactionRecordRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @CircuitBreaker(name = "paymentCircuitBreaker", fallbackMethod = "fallbackProcessRefund")
    @Transactional
    public void processRefund(RefundRequest request) {

        Account customerAccount = accountRepository.findByAccountNumber("12345678");
        Account storeAccount = accountRepository.findByAccountNumber("87654321");

        Long refundId = request.getRefundId();
        BigDecimal amount = request.getAmount();

        TransactionEnum.TransactionType transactionType = TransactionEnum.TransactionType.REFUND;
        TransactionEnum.RefundStatus refundStatus = TransactionEnum.RefundStatus.PENDING;
        Long externalId_pending = saveRefundRecord(amount, transactionType, refundStatus);

        RefundResponse response = createRefundResponse(refundId, externalId_pending,
                refundStatus.toString());

        sendResponseToStore(response);

        validateTransaction(request, amount);

        transferAmountWithRetry(customerAccount, storeAccount, amount, 5);

        Long externalId_completed = saveRefundRecord(amount, transactionType, TransactionEnum.RefundStatus.COMPLETED);

        response = createRefundResponse(refundId, externalId_completed,
                TransactionEnum.TransactionStatus.COMPLETED.toString());

        sendResponseToStore(response);
    }

    public ResponseEntity<String> fallbackProcessRefund(RefundRequest refundRequest, Throwable throwable) {
        System.out.println("Fallback: Refund processing failed. Reason: " + throwable.getMessage());
        return ResponseEntity.status(503).body(
                "Service temporarily unavailable for refund " + refundRequest.getRefundId() +" . Please try again later.");
    }

    private void sendResponseToStore(RefundResponse response) {
        String routingKey = "refund.status.update";
        rabbitTemplate.convertAndSend(routingKey, response);
        System.out.println("Refund response sent to store: " + response);
    }

    private void validateTransaction(RefundRequest request, BigDecimal amount)
            throws InsufficientBalanceException, NegativeTransferAmountException, PaymentMethodsException {

        String message = "";
        if (amount.compareTo(BigDecimal.valueOf(0.01)) <= 0) {
            message = new NegativeTransferAmountException().toString();
            handleRefundError(request, amount, message);
            throw new NegativeTransferAmountException();
        }

        Account refundAccount = accountRepository.findByAccountNumber(request.getCardCustomer().toString());

        if(refundAccount.getAccountNumber().equals("87654321d")){
            if (refundAccount.getPaymentMethods() != TransactionEnum.PaymentMethods.CREDIT_CARD) {
                message = new PaymentMethodsException().toString();
                handleRefundError(request, amount, message);
                throw new PaymentMethodsException();
            }

            if (refundAccount.getBalance().compareTo(amount) < 0) {
                message = new InsufficientBalanceException().toString();
                handleRefundError(request, amount, message);
                throw new InsufficientBalanceException();
            }
        }
    }

    public void transferAmount(Account customerAccount, Account storeAccount, BigDecimal amount) {
        try {
            customerAccount.setBalance(customerAccount.getBalance().add(amount));
            storeAccount.setBalance(storeAccount.getBalance().subtract(amount));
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

    private RefundResponse createRefundResponse(Long refundId, Long externalId,
                                                  String refundStatus) {
        RefundResponse response = new RefundResponse(refundId, externalId, refundStatus);
        response.setRefundId(refundId);
        response.setExternalId(externalId);
        response.setRefundStatus(refundStatus);
        return response;
    }

    private void handleRefundError(RefundRequest request, BigDecimal amount, String message) {
        TransactionEnum.TransactionType transactionType = TransactionEnum.TransactionType.REFUND;
        TransactionEnum.RefundStatus refundStatus = TransactionEnum.RefundStatus.ERROR;

        Long refundId = request.getRefundId();
        Long externalId_error = saveRefundRecord(amount, transactionType, refundStatus);
        String refundStatusString = refundStatus.toString();

        RefundResponse response = createRefundResponse(refundId, externalId_error,
                refundStatusString);

        sendResponseToStore(response);

    }

    private Long saveRefundRecord(BigDecimal amount, TransactionEnum.TransactionType transactionType,
                                   TransactionEnum.RefundStatus refundStatus) {
        TransactionRecord transactionRecord = new TransactionRecord(
                amount, transactionType, refundStatus);
        transactionRecordRepository.save(transactionRecord);
        return transactionRecord.getTransactionRecordId();
    }
}
