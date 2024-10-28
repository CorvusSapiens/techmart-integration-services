//package com.comp5348.group06.Bank.service;
//
//import com.comp5348.group06.Bank.client.StoreFeignClient;
//import com.comp5348.group06.Bank.config.RabbitMQConfig;
//import com.comp5348.group06.Bank.dto.TransactionRecordDTO;
//import com.comp5348.group06.Bank.errors.InsufficientBalanceException;
//import com.comp5348.group06.Bank.errors.NegativeTransferAmountException;
//import com.comp5348.group06.Bank.errors.PaymentMethodsException;
//import com.comp5348.group06.Bank.model.Account;
//import com.comp5348.group06.Bank.model.TransactionRecord;
//import com.comp5348.group06.Bank.repository.AccountRepository;
//import com.comp5348.group06.Bank.repository.TransactionRecordRepository;
//import com.comp5348.group06.Bank.status.TransactionEnum;
//import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
//import jakarta.transaction.Transactional;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.HttpClientErrorException;
//
//import java.math.BigDecimal;
//
//@Service
//public class TransactionRecordService {
//
//    private final AccountRepository accountRepository;
//    private final TransactionRecordRepository transactionRecordRepository;
//    private final StoreFeignClient storeFeignClient;
//    private final RabbitTemplate rabbitTemplate;
//
//    @Autowired
//    public TransactionRecordService(AccountRepository accountRepository, TransactionRecordRepository transactionRecordRepository, StoreFeignClient storeFeignClient, RabbitTemplate rabbitTemplate) {
//        this.accountRepository = accountRepository;
//        this.transactionRecordRepository = transactionRecordRepository;
//        this.storeFeignClient = storeFeignClient;
//        this.rabbitTemplate = rabbitTemplate;
//    }
//
//    public void sendStatusUpdate(Long orderId, String transactionStatus, String transactionType) {
//        String message = String.format("Order ID: %d, Status: %s, Type: %s", orderId, transactionStatus, transactionType);
//        rabbitTemplate.convertAndSend(RabbitMQConfig.PAYMENT_EXCHANGE, RabbitMQConfig.PAYMENT_ROUTING_KEY, message);
//        System.out.println("Sent message to RabbitMQ: " + message);
//    }
//
//    @CircuitBreaker(name = "bankService", fallbackMethod = "fallbackGetOrderId")
//    public Long getOrderId(Long customerId) {
//        return storeFeignClient.getOrderIdByCustomer(customerId);
//    }
//
//    @CircuitBreaker(name = "bankService", fallbackMethod = "fallbackUpdateOrderStatus")
//    public void updateOrderStatus(Long orderId, String status, String type, String message) {
//        storeFeignClient.updateOrderStatus(orderId, status, type, message);
//        sendStatusUpdate(orderId, status, type);
//    }
//
//    public Long fallbackGetOrderId(Long customerId, Throwable throwable) {
//        System.err.println("Fallback: Unable to get order ID for customer " + customerId + ". Error: " + throwable.getMessage());
//        return -1L;
//    }
//
//    public String fallbackUpdateOrderStatus(Long orderId, String status, String type, Throwable throwable) {
//        String errorMessage = String.format("Fallback: Unable to update order status for order %d. Error: %s",
//                orderId, throwable.getMessage());
//        System.err.println(errorMessage);
//
//        sendStatusUpdate(orderId, "ERROR", type);
//        return "Fallback: Failed to update order status.";
//    }
//
//
//    @Transactional
//    public TransactionRecordDTO performTransaction(
//            Long fromCustomerId, Long fromAccountId,
//            Long toCustomerId, Long toAccountId,
//            BigDecimal amount, String memo)
//            throws InsufficientBalanceException, HttpClientErrorException {
//
//        Account fromAccount = accountRepository.getReferenceById(fromAccountId);
//        Account toAccount = accountRepository.getReferenceById(toAccountId);
//
//        try {
//            TransactionEnum.TransactionType transactionType = determineTransactionType(fromAccount);
//            TransactionEnum.TransactionStatus transactionStatus = TransactionEnum.TransactionStatus.PENDING;
//            Long customerId = determineCustomerId(fromAccount, fromCustomerId, toCustomerId);
//            Long orderId = getOrderId(customerId);
//
//            updateOrderStatus(orderId, transactionStatus.toString(), transactionType.toString(), null);
//
//            if (orderId == -1L) {
//                throw new RuntimeException("Unable to retrieve order ID for customer " + customerId);
//            }
//
//            validateTransaction(fromAccount, fromCustomerId, toAccount, memo, amount);
//
//            saveTransactionRecord(amount, fromAccount, toAccount, memo, transactionType, transactionStatus);
//
//            transactionStatus = TransactionEnum.TransactionStatus.APPROVED;
//
//            updateOrderStatus(orderId, transactionStatus.toString(), transactionType.toString(), null);
//
//            return new TransactionRecordDTO(
//                    transactionRecordRepository.save(new TransactionRecord(
//                            amount,  transactionType, transactionStatus))
//            );
//
//        } catch (Exception e) {
//            String message = "Failed to update order status in Store service: " + e.getMessage();
//            handleTransactionError(amount, fromAccount, toAccount, memo, message);
//            throw new RuntimeException(message, e);
//        }
//
//    }
//
//    private void validateTransaction(Account fromAccount, Long fromCustomerId, Account toAccount, String memo, BigDecimal amount)
//            throws InsufficientBalanceException, NegativeTransferAmountException, PaymentMethodsException {
//
//        String message = "";
//        if (amount.compareTo(BigDecimal.valueOf(0.01)) <= 0) {
//            message = new NegativeTransferAmountException().toString();
//            handleTransactionError(amount, fromAccount, toAccount, memo, message);
//            throw new NegativeTransferAmountException();
//        }
//
//        if (fromAccount.getCustomer().getCustomerId() == fromCustomerId) {
//            if (fromAccount.getPaymentMethods() != TransactionEnum.PaymentMethods.CREDIT_CARD) {
//                message = new PaymentMethodsException().toString();
//                handleTransactionError(amount, fromAccount, toAccount, memo, message);
//                throw new PaymentMethodsException();
//            }
//
////            if (BigDecimal.valueOf(fromAccount.getBalance()).compareTo(amount) < 0) {
////                message = new InsufficientBalanceException().toString();
////                handleTransactionError(amount, fromAccount, toAccount, memo, message);
////                throw new InsufficientBalanceException();
////            }
//        }
//    }
//
//    private TransactionEnum.TransactionType determineTransactionType(Account account) {
//        return account.getAccountType() == TransactionEnum.AccountType.Customer
//                ? TransactionEnum.TransactionType.PAYMENT
//                : TransactionEnum.TransactionType.REFUND;
//    }
//
//    private Long determineCustomerId(Account fromAccount, Long fromCustomerId, Long toCustomerId) {
//        return fromAccount.getAccountType() == TransactionEnum.AccountType.Customer
//                ? fromCustomerId
//                : toCustomerId;
//    }
//
//
//
//    private void saveTransactionRecord(BigDecimal amount, Account fromAccount, Account toAccount,
//                                       String memo, TransactionEnum.TransactionType transactionType,
//                                       TransactionEnum.TransactionStatus transactionStatus) {
//        TransactionRecord transactionRecord = new TransactionRecord(
//                amount, transactionType, transactionStatus);
//        transactionRecordRepository.save(transactionRecord);
//    }
//
//    private void handleTransactionError(BigDecimal amount, Account fromAccount, Account toAccount,
//                                        String memo, String message) {
//        TransactionEnum.TransactionType transactionType = determineTransactionType(fromAccount);
//        TransactionEnum.TransactionStatus transactionStatus = TransactionEnum.TransactionStatus.ERROR;
//
//        saveTransactionRecord(amount, fromAccount, toAccount, memo, transactionType, transactionStatus);
//
//        Long customerId = determineCustomerId(fromAccount, fromAccount.getCustomer().getCustomerId(),
//                toAccount.getCustomer().getCustomerId());
//
//        Long orderId = getOrderId(customerId);
//
//        updateOrderStatus(orderId, transactionStatus.toString(), transactionType.toString(), message);
//
//    }
//
////    @Transactional
////    public Long getTransactionId(){
////        Long transactionId =
////    }
//
//}