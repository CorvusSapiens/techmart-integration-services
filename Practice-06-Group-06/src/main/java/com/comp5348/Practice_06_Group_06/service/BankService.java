package com.comp5348.Practice_06_Group_06.service;

import com.comp5348.Practice_06_Group_06.dto.BankDTO;
import com.comp5348.Practice_06_Group_06.errors.InsufficientBalanceException;
import com.comp5348.Practice_06_Group_06.errors.InsufficientStockException;
import com.comp5348.Practice_06_Group_06.model.Bank;
import com.comp5348.Practice_06_Group_06.model.Customer;
import com.comp5348.Practice_06_Group_06.model.Order;
import com.comp5348.Practice_06_Group_06.model.Store;
import com.comp5348.Practice_06_Group_06.repository.BankRepository;
import com.comp5348.Practice_06_Group_06.repository.CustomerRepository;
import com.comp5348.Practice_06_Group_06.repository.OrderRepository;
import com.comp5348.Practice_06_Group_06.repository.StoreRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BankService {
    private final BankRepository bankRepository;
    private final CustomerRepository customerRepository;
    private final StoreRepository storeRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public BankService(BankRepository bankRepository, CustomerRepository customerRepository, StoreRepository storeRepository, OrderRepository orderRepository) {
        this.bankRepository = bankRepository;
        this.customerRepository = customerRepository;
        this.storeRepository = storeRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public BankDTO transferPayment(Long customerId, Long storeId, Long orderId){
        Customer customer = customerRepository.getReferenceById(customerId);
        Store store = storeRepository.getReferenceById(storeId);
        Bank customerBank = bankRepository.findByCustomer(customer);
        Bank storeBank = bankRepository.findByStore(store);
        Order order = orderRepository.getReferenceById(orderId);
        double totalPrice = order.getItemAmount()*order.getItem().getItemPrice();

        if (customerBank.getBalance() < totalPrice) {
            throw new InsufficientBalanceException("Customer has insufficient balance for this payment.");
        }

        customerBank.setBalance(customerBank.getBalance() - totalPrice);
        //等订单确认收货钱才能转到商家中
        storeBank.setBalance(storeBank.getBalance() + totalPrice);

        bankRepository.save(customerBank);
        bankRepository.save(storeBank);

        return new BankDTO(storeBank);
    }
}
