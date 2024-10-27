package com.comp5348.group06.Bank.controller;

import com.comp5348.group06.Bank.dto.TransferRequest;
import com.comp5348.group06.Bank.dto.TransactionRecordDTO;
import com.comp5348.group06.Bank.errors.InsufficientBalanceException;
import com.comp5348.group06.Bank.errors.NegativeTransferAmountException;
import com.comp5348.group06.Bank.errors.PaymentMethodsException;
import com.comp5348.group06.Bank.service.TransactionRecordService;
import com.comp5348.group06.Bank.status.TransactionEnum;
import com.comp5348.group06.Bank.status.TransferBalanceLockingMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/customer/{fromCustomerId}/account/{fromAccountId}/transaction_record")
public class TransactionRecordController {

    private final TransactionRecordService transactionRecordService;

    @Autowired
    public TransactionRecordController(TransactionRecordService transactionRecordService) {
        this.transactionRecordService = transactionRecordService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@PathVariable Long fromCustomerId,
                                      @PathVariable Long fromAccountId,
                                      @RequestBody TransferRequest request) {
//        TransferBalanceLockingMode lockingMode = request.getLockingMode();
        try {
            TransactionRecordDTO transactionRecord = transactionRecordService
                    .performTransaction(fromCustomerId, fromAccountId,
                            request.toCustomerId, request.toAccountId,
                            request.amount, request.memo
//                            lockingMode
                    );
            return ResponseEntity.ok(Map.of(
                    "type", request.transactionType,
                    "status", TransactionEnum.TransactionStatus.APPROVED,
                    "transaction", transactionRecord
            ));
        } catch (InsufficientBalanceException | PaymentMethodsException | NegativeTransferAmountException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "type", request.transactionType,
                    "status", TransactionEnum.TransactionStatus.FAILED,
                    "message", e
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "type", request.transactionType,
                    "status", TransactionEnum.TransactionStatus.ERROR,
                    "message", e
            ));
        }
    }

//    @PostMapping("/deposit")
//    public ResponseEntity<?> deposit(@PathVariable("fromCustomerId") Long toCustomerId,
//                                     @PathVariable("accountId") Long toAccountId,
//                                     @RequestBody DepositWithdrawRequest request,
//                                     @RequestParam TransferBalanceLockingMode lockingMode) {
//        TransactionRecordDTO transactionRecord = transactionRecordService
//                .performTransaction(null, null,
//                        toCustomerId, toAccountId,
//                        request.amount, "Deposit.", lockingMode);
//        return ResponseEntity.ok(transactionRecord);
//    }
//
//    public static class DepositWithdrawRequest {
//        public double amount;
//    }
}