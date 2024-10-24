package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.OrderDTO;
import com.comp5348.group06.onlinestore.errors.*;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.*;
import com.comp5348.group06.onlinestore.status.OrderEnum;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final CustomerRepository customerRepository;
    private final PaymentRepository paymentRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository, ItemRepository itemRepository,
                        CustomerRepository customerRepository, PaymentRepository paymentRepository){
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.customerRepository = customerRepository;
        this.paymentRepository = paymentRepository;
    }

    //TODO: create order
    // Maybe wrong logic
    @Transactional
    public OrderDTO placeOrder(Long customerId, Long itemId, int itemAmount, String shippingAddress){
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
        int totalAvailableStock  = item.getTotalStock();
        if(totalAvailableStock < itemAmount) {
            throw new InsufficientStockException(item.getItemId());
        }
        BigDecimal totalPrice = BigDecimal.valueOf(item.getPrice() * itemAmount);
        Order order = new Order(customer,item, itemAmount, totalPrice, shippingAddress);
        order = orderRepository.save(order);
        return new OrderDTO(order);
    }

    @Transactional
    public List<OrderDTO> findAllByCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        List<Order> orders = orderRepository.findAllByCustomer(customer);
        if (orders.isEmpty()) {
            throw new RuntimeException("Could not find customer " + customerId + " or this customer has on order");
        }
        ArrayList<OrderDTO> orderDTOS = new ArrayList<>();
        for (Order order : orders) {
            orderDTOS.add(new OrderDTO(order));
        }
        return orderDTOS;
    }

    @Transactional
    public OrderDTO findOneByCustomer (Long orderId, Long customerId){
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        Order order = orderRepository.findByOrderIdAndCustomer(orderId, customer)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return new OrderDTO(order);
    }

    //TODO: update order status when payment complete
    @Transactional
    public OrderDTO pendingOrder(OrderDTO orderDTO, long paymentId) {
        Customer customer = customerRepository.findById(orderDTO.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(orderDTO.getCustomerId()));
        Payment payment = paymentRepository.findByPaymentIdAndCustomer(paymentId, customer)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));
        if(payment.getPaymentStatus() != PaymentEnum.PaymentStatus.COMPLETED) {
            throw new InvalidPaymentStatusException();
        }
        Order order = orderRepository.findByOrderIdAndCustomer(orderDTO.getOrderId(), customer)
                .orElseThrow(() -> new OrderNotFoundException(orderDTO.getOrderId()));
        order.setOrderStatus(OrderEnum.OrderStatus.PENDING);
        order.setPayment(payment);
        return new OrderDTO(orderRepository.save(order));
    }

    //TODO: cancel order when delivery is before shipping
    public OrderDTO cancelOrder(OrderDTO orderDTO) {
        Customer customer = customerRepository.findById(orderDTO.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(orderDTO.getCustomerId()));
        Order order = orderRepository.findByOrderIdAndCustomer(orderDTO.getOrderId(), customer)
                .orElseThrow(() -> new OrderNotFoundException(orderDTO.getOrderId()));
        if(order.getOrderStatus() != OrderEnum.OrderStatus.SHIPPING) {
            throw new InvalidOrderStatusException();
        }
        order.setOrderStatus(OrderEnum.OrderStatus.CANCELLED);
        return new OrderDTO(orderRepository.save(order));
    }

}
