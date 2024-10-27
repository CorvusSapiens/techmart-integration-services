package com.comp5348.group06.Bank.controller;

import com.comp5348.group06.Bank.dto.PaymentRequest;
import com.comp5348.group06.Bank.dto.RefundRequest;
import com.comp5348.group06.Bank.service.PaymentService;
import com.comp5348.group06.Bank.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class TransactionRecordController {

    private final PaymentService paymentService;
    private final RefundService refundService;

    @Autowired
    public TransactionRecordController(PaymentService paymentService, RefundService refundService) {
        this.paymentService = paymentService;
        this.refundService = refundService;
    }

    @PostMapping("/request")
    public void receivePaymentRequest(@RequestBody PaymentRequest request){
        paymentService.processPayment(request);
    }

    @PostMapping("/refund")
    public void receiveRefundRequest(@RequestBody RefundRequest request){
        refundService.processRefund(request);
    }


//    @PostMapping("/transfer")
//    public ResponseEntity<?> transfer(@PathVariable Long fromCustomerId,
//                                      @PathVariable Long fromAccountId,
//                                      @RequestBody TransferRequest request) {
////        TransferBalanceLockingMode lockingMode = request.getLockingMode();
//        try {
//            TransactionRecordDTO transactionRecord = transactionRecordService
//                    .performTransaction(fromCustomerId, fromAccountId,
//                            request.toCustomerId, request.toAccountId,
//                            request.amount, request.memo
////                            lockingMode
//                    );
//            return ResponseEntity.ok(Map.of(
//                    "type", request.transactionType,
//                    "status", TransactionEnum.TransactionStatus.APPROVED,
//                    "transaction", transactionRecord
//            ));
//        } catch (InsufficientBalanceException | PaymentMethodsException | NegativeTransferAmountException e) {
//            return ResponseEntity.badRequest().body(Map.of(
//                    "type", request.transactionType,
//                    "status", TransactionEnum.TransactionStatus.FAILED,
//                    "message", e
//            ));
//        } catch (Exception e) {
//            return ResponseEntity.status(500).body(Map.of(
//                    "type", request.transactionType,
//                    "status", TransactionEnum.TransactionStatus.ERROR,
//                    "message", e
//            ));
//        }
//    }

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