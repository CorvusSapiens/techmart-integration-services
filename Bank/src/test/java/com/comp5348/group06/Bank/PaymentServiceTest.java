package com.comp5348.group06.Bank;

import com.comp5348.group06.Bank.dto.PaymentRequest;
import com.comp5348.group06.Bank.dto.PaymentResponse;
import com.comp5348.group06.Bank.errors.InsufficientBalanceException;
import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.repository.AccountRepository;
import com.comp5348.group06.Bank.repository.TransactionRecordRepository;
import com.comp5348.group06.Bank.service.PaymentService;
import com.comp5348.group06.Bank.status.TransactionEnum;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRecordRepository transactionRecordRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private Account customerAccount;

    @Mock
    private Account storeAccount;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest paymentRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 初始化测试数据
        customerAccount = new Account();
        customerAccount.setAccountNumber("12345678");
        customerAccount.setBalance(BigDecimal.valueOf(1000));
        customerAccount.setPaymentMethods(TransactionEnum.PaymentMethods.CREDIT_CARD);

        storeAccount = new Account();
        storeAccount.setAccountNumber("87654321");
        storeAccount.setBalance(BigDecimal.ZERO);

        paymentRequest = new PaymentRequest();
        paymentRequest.setPaymentId(1L);
        paymentRequest.setAmount(BigDecimal.valueOf(100));
        paymentRequest.setCardCustomer(12345678);

        // Mock数据库查询返回
        when(accountRepository.findByAccountNumber("12345678")).thenReturn(customerAccount);
        when(accountRepository.findByAccountNumber("87654321")).thenReturn(storeAccount);
    }

    @Test
    void processPayment_shouldTransferAmountSuccessfully() {
        // 执行测试的目标方法
        paymentService.processPayment(paymentRequest);

        // 验证余额转账逻辑
        verify(accountRepository, times(2)).findByAccountNumber("12345678");
        verify(accountRepository, times(1)).findByAccountNumber("87654321");
        verify(transactionRecordRepository, times(2)).save(any());

        // 验证余额是否正确更新
        assert customerAccount.getBalance().compareTo(BigDecimal.valueOf(900)) == 0;
        assert storeAccount.getBalance().compareTo(BigDecimal.valueOf(100)) == 0;
    }

    @Test
    void processPayment_shouldThrowInsufficientBalanceException() {
        // 设置账户余额不足
        customerAccount.setBalance(BigDecimal.valueOf(50));

        // 验证是否抛出 InsufficientBalanceException
        assertThrows(InsufficientBalanceException.class, () -> {
            paymentService.processPayment(paymentRequest);
        });

        // 验证错误处理逻辑是否调用
        verify(rabbitTemplate, times(2)).convertAndSend(anyString(), any(PaymentResponse.class));
    }

//    @Test
//    void processPayment_shouldRetryOnOptimisticLockException() {
//        // 模拟第一次调用时抛出 OptimisticLockException，之后成功
//        doThrow(new OptimisticLockException()).doNothing()
//                .when(accountRepository).save(any(Account.class));
//
//        // 执行测试的目标方法
//        paymentService.processPayment(paymentRequest);
//
//        // 验证重试逻辑被调用
//        verify(accountRepository, times(2)).save(any(Account.class));
//    }

//    @Test
//    void processPayment_shouldRetryOnOptimisticLockException() {
//        PaymentRequest paymentRequest = new PaymentRequest();
//        paymentRequest.setPaymentId(1L);
//        paymentRequest.setAmount(BigDecimal.valueOf(100));
//
//        // 模拟账户行为
//        when(accountRepository.findByAccountNumber("12345678")).thenReturn(customerAccount);
//        when(accountRepository.findByAccountNumber("87654321")).thenReturn(storeAccount);
//        when(customerAccount.getBalance()).thenReturn(BigDecimal.valueOf(200));
//        when(storeAccount.getBalance()).thenReturn(BigDecimal.ZERO);
//
//        // 模拟 transferAmount 方法的行为：第一次抛出 OptimisticLockException，之后正常执行
//        doThrow(new OptimisticLockException())
//                .doNothing()
//                .when(paymentService).transferAmount(customerAccount, storeAccount, BigDecimal.valueOf(100));
//
//        // 执行支付流程
//        paymentService.processPayment(paymentRequest);
//
//        // 验证 transferAmount 方法被调用了两次（一次失败重试，一次成功）
//        verify(paymentService, times(2)).transferAmount(customerAccount, storeAccount, BigDecimal.valueOf(100));
//
//        // 验证账户余额的变化是否符合预期
//        verify(customerAccount, times(1)).setBalance(BigDecimal.valueOf(100).negate());
//        verify(storeAccount, times(1)).setBalance(BigDecimal.valueOf(100));
//    }

}
