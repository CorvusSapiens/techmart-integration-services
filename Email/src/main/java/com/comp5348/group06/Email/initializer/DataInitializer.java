package com.comp5348.group06.Email.initializer;

import com.comp5348.group06.Email.model.Customer;
import com.comp5348.group06.Email.model.Email;
import com.comp5348.group06.Email.repository.CustomerRepository;
import com.comp5348.group06.Email.repository.EmailRepository;
import com.comp5348.group06.Email.status.EmailEnum;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initDatabase(CustomerRepository customerRepository, EmailRepository emailRepository) {
        return args -> {
            customerRepository.deleteAll();
            emailRepository.deleteAll();

            Customer customer = new Customer("customer", "COMP5348", "comp5348@example.com", 1234567890L, "group06", "comp5348");
            Customer store = new Customer("store", "COMP5348", "ExcellentGoodsShop@success.com", 9876543210L, "group06.store", "comp5348");
            Customer mikeJohnson = new Customer("mike_johnson", "password789", "mike.johnson@example.com", 1122334455L, "Mike", "Johnson");

            customerRepository.saveAll(List.of(customer, store, mikeJohnson));

            Email email1 = new Email("ExcellentGoodsShop@success.com", "comp5348@example.com", "Order Confirmation", "Your order has been received and is being processed.", EmailEnum.EmailStatus.FAILED);
            Email email2 = new Email("ExcellentGoodsShop@success.com", "comp5348@example.com", "Order Shipped", "Your order has been shipped and is on the way.", EmailEnum.EmailStatus.PENDING);
            Email email3 = new Email("ExcellentGoodsShop@success.com", "comp5348@example.com", "Order Delivered", "Your order has been delivered successfully.", EmailEnum.EmailStatus.FAILED);

            emailRepository.saveAll(List.of(email1, email2, email3));

            System.out.println("Sample customer, account, transaction, and order data initialized");
        };
    }
}
