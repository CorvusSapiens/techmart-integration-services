package com.comp5348.group06.Bank.initializer;

import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.Customer;
import com.comp5348.group06.Bank.model.TransactionRecord;
import com.comp5348.group06.Bank.repository.AccountRepository;
import com.comp5348.group06.Bank.repository.CustomerRepository;
import com.comp5348.group06.Bank.repository.TransactionRecordRepository;
import com.comp5348.group06.Bank.status.TransactionEnum;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Component
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(CustomerRepository customerRepository, AccountRepository accountRepository, TransactionRecordRepository transactionRecordRepository) {
        return args -> {
            customerRepository.deleteAll();
            accountRepository.deleteAll();
            transactionRecordRepository.deleteAll();

            Customer customer = new Customer("customer", "COMP5348", "comp5348@example.com", 1234567890L, "group06", "comp5348", Set.of());
            Customer store = new Customer("store", "COMP5348", "ExcellentGoodsShop@success.com", 9876543210L, "group06.store", "comp5348", Set.of());
            Customer mikeJohnson = new Customer("mike_johnson", "password789", "mike.johnson@example.com", 1122334455L, "Mike", "Johnson", Set.of());

            customerRepository.saveAll(List.of(customer, store, mikeJohnson));

            Account account1 = new Account(customer, "Customer's Savings Account", "12345678", BigDecimal.valueOf(1000.00));
            Account account2 = new Account(store, "Store's Checking Account", "87654321", BigDecimal.valueOf(2000.00));
            Account account3 = new Account(mikeJohnson, "Mike's Business Account", "11223344", BigDecimal.valueOf(5000.00));

            accountRepository.saveAll(List.of(account1, account2, account3));

            TransactionRecord transaction1 = new TransactionRecord(BigDecimal.valueOf(100.00), TransactionEnum.TransactionType.PAYMENT, TransactionEnum.TransactionStatus.COMPLETED);
            transaction1.setFromAccount(account1);
            transaction1.setToAccount(account2);

            TransactionRecord transaction2 = new TransactionRecord(BigDecimal.valueOf(200.00), TransactionEnum.TransactionType.PAYMENT, TransactionEnum.PaymentStatus.COMPLETED);
            transaction2.setFromAccount(account2);
            transaction2.setToAccount(account3);

            TransactionRecord transaction3 = new TransactionRecord(BigDecimal.valueOf(150.00), TransactionEnum.TransactionType.REFUND, TransactionEnum.RefundStatus.ERROR);
            transaction3.setFromAccount(account3);
            transaction3.setToAccount(account1);

            transactionRecordRepository.saveAll(List.of(transaction1, transaction2, transaction3));

            System.out.println("Sample customer, account, and transaction data initialized");
        };
    }
}