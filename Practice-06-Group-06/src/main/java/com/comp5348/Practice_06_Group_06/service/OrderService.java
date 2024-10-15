package com.comp5348.Practice_06_Group_06.service;

import com.comp5348.Practice_06_Group_06.dto.OrderDTO;
import com.comp5348.Practice_06_Group_06.errors.InsufficientStockException;
import com.comp5348.Practice_06_Group_06.model.*;
import com.comp5348.Practice_06_Group_06.repository.CustomerRepository;
import com.comp5348.Practice_06_Group_06.repository.ItemRepository;
import com.comp5348.Practice_06_Group_06.repository.OrderRepository;
import com.comp5348.Practice_06_Group_06.repository.StoreRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final CustomerRepository customerRepository;
    private final StoreRepository storeRepository;
    private final StoreService storeService;
    private final WarehouseService warehouseService;

    @Autowired
    public OrderService(OrderRepository orderRepository, ItemRepository itemRepository, CustomerRepository customerRepository, StoreRepository storeRepository, StoreService storeService, WarehouseService warehouseService){
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.customerRepository = customerRepository;
        this.storeRepository = storeRepository;
        this.storeService = storeService;
        this.warehouseService = warehouseService;
    }

    @Transactional
    public OrderDTO placeOrder(Long customerId, Long storeId, Long itemId, String orderStatus, Integer itemAmount){
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new RuntimeException("Customer not found"));
        Store store = storeRepository.findById(storeId).orElseThrow(() -> new RuntimeException("Store not found"));
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new RuntimeException("Item not found"));
        int totalAvailableStock  = warehouseService.calculateTotalStock(item);
        if(totalAvailableStock < itemAmount) {
            throw new InsufficientStockException("Insufficient stock for item: " + item.getItemName());
        }
            Order order = new Order(customer, store, item, orderStatus, itemAmount);
            order = orderRepository.save(order);
            return new OrderDTO(order);

    }

    @Transactional
    public OrderDTO getOrder(Long orderId, Long customerId){
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new RuntimeException("Customer not found"));
        Order order = orderRepository.findByIdAAndCustomer(orderId, customer);
        return new OrderDTO(order);
    }
}
