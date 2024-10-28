package com.comp5348.group06.Delivery.initializer;
import com.comp5348.group06.Delivery.model.Customer;
import com.comp5348.group06.Delivery.model.Order;
import com.comp5348.group06.Delivery.repository.CustomerRepository;
import com.comp5348.group06.Delivery.repository.OrderRepository;
import com.comp5348.group06.Delivery.status.DeliveryStatus;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initDatabase(CustomerRepository customerRepository, OrderRepository orderRepository) {
        return args -> {
            customerRepository.deleteAll();
            orderRepository.deleteAll();

            Customer customer = new Customer("customer", "COMP5348", "comp5348@example.com", 1234567890L, "group06", "comp5348");
            Customer store = new Customer("store", "COMP5348", "ExcellentGoodsShop@success.com", 9876543210L, "group06.store", "comp5348");
            Customer mikeJohnson = new Customer("mike_johnson", "password789", "mike.johnson@example.com", 1122334455L, "Mike", "Johnson");

            customerRepository.saveAll(List.of(customer, store, mikeJohnson));

            Order order1 = new Order(customer, "123 Main St, Cityville", DeliveryStatus.RECEIVED);
            Order order2 = new Order(store, "456 Oak St, Townsville", DeliveryStatus.SHIPPING);
            Order order3 = new Order(mikeJohnson, "789 Pine St, Villagetown", DeliveryStatus.COMPLETE);

            orderRepository.saveAll(List.of(order1, order2, order3));

            System.out.println("Sample customer, account, transaction, and order data initialized");
        };
    }
}
