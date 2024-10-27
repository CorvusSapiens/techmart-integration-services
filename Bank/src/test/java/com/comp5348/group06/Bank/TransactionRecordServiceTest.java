package com.comp5348.group06.Bank;

import com.comp5348.group06.Bank.client.StoreFeignClient;
import com.comp5348.group06.Bank.dto.TransactionRecordDTO;
import com.comp5348.group06.Bank.errors.InsufficientBalanceException;
import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.repository.AccountRepository;
import com.comp5348.group06.Bank.repository.TransactionRecordRepository;
import com.comp5348.group06.Bank.service.TransactionRecordService;
import com.comp5348.group06.Bank.status.TransactionEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TransactionRecordServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRecordRepository transactionRecordRepository;

    @Mock
    private StoreFeignClient storeFeignClient;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private TransactionRecordService transactionRecordService;

    private Account fromAccount;
    private Account toAccount;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);

        // 初始化测试数据
        fromAccount = new Account();
        fromAccount.setAccountId(1L);
        fromAccount.setBalance(1000.0);
        fromAccount.setAccountType(TransactionEnum.AccountType.Customer);

        toAccount = new Account();
        toAccount.setAccountId(2L);
        toAccount.setBalance(500.0);
        toAccount.setAccountType(TransactionEnum.AccountType.Store);
    }

    @Test
    public void testPerformTransaction_Success() throws Exception {
        // 模拟仓库返回的 Account 数据
        when(accountRepository.getReferenceById(1L)).thenReturn(fromAccount);
        when(accountRepository.getReferenceById(2L)).thenReturn(toAccount);
        when(storeFeignClient.getOrderIdByCustomer(1L)).thenReturn(123L);

        // 调用方法并进行断言
        TransactionRecordDTO result = transactionRecordService.performTransaction(
                1L, 1L, 2L, 2L, BigDecimal.valueOf(100.0), "Test transaction");

        assertNotNull(result);
        assertEquals(900.0, fromAccount.getBalance());
        assertEquals(600.0, toAccount.getBalance());

        // 验证状态更新和消息发送调用
        verify(storeFeignClient, times(2)).updateOrderStatus(eq(123L), anyString(), anyString(), isNull());
        verify(rabbitTemplate, times(2)).convertAndSend(anyString(), anyString(), anyString());
    }

    @Test
    public void testPerformTransaction_InsufficientBalance() {
        fromAccount.setBalance(50.0); // 设置余额不足

        when(accountRepository.getReferenceById(1L)).thenReturn(fromAccount);
        when(accountRepository.getReferenceById(2L)).thenReturn(toAccount);
        when(storeFeignClient.getOrderIdByCustomer(1L)).thenReturn(123L);

        // 断言抛出 InsufficientBalanceException
        assertThrows(InsufficientBalanceException.class, () -> {
            transactionRecordService.performTransaction(
                    1L, 1L, 2L, 2L, BigDecimal.valueOf(100.0), "Test transaction");
        });

        // 验证状态更新调用是否发生
        verify(storeFeignClient, times(1)).updateOrderStatus(eq(123L), eq("ERROR"), eq("PAYMENT"), anyString());
    }

    @Test
    public void testFallbackGetOrderId() {
        // 调用熔断器降级方法
        Long result = transactionRecordService.fallbackGetOrderId(1L, new RuntimeException("Service unavailable"));
        assertEquals(-1L, result);
    }

    @Test
    public void testFallbackUpdateOrderStatus() {
        // 调用熔断器降级方法
        String result = transactionRecordService.fallbackUpdateOrderStatus(123L, "ERROR", "PAYMENT",
                new RuntimeException("Service unavailable"));
        assertEquals("Fallback: Failed to update order status.", result);
    }
}
