package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.client.WarehouseItemClient;
import com.comp5348.group06.onlinestore.dto.DeliveryDTO;
import com.comp5348.group06.onlinestore.dto.OrderDTO;
import com.comp5348.group06.onlinestore.errors.*;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.*;
import com.comp5348.group06.onlinestore.status.DeliveryEnum;
import com.comp5348.group06.onlinestore.status.EmailEnum;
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
    private final DeliveryRepository deliveryRepository;
    private final EmailRepository emailRepository;
    private WarehouseItemClient warehouseItemClient;

    @Autowired
    public OrderService(OrderRepository orderRepository, ItemRepository itemRepository,
                        CustomerRepository customerRepository, PaymentRepository paymentRepository, DeliveryRepository deliveryRepository, EmailRepository emailRepository){
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.customerRepository = customerRepository;
        this.paymentRepository = paymentRepository;
        this.deliveryRepository = deliveryRepository;
        this.emailRepository = emailRepository;
    }


    @Transactional
    public OrderDTO placeOrder(Long customerId, Long itemId, int itemAmount, String shippingAddress){
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
        BigDecimal totalPrice = BigDecimal.valueOf(item.getPrice() * itemAmount);
        Order order = new Order(customer,item, itemAmount, totalPrice, shippingAddress);
        order = orderRepository.save(order);

        //check stock availability
        Boolean isAvailable = warehouseItemClient.checkStock(itemId, order.getOrderId());
        if (!isAvailable) {
            throw new InsufficientStockException(itemId);
        }

        //allocate warehouse
        List<DeliveryDTO> deliveries = warehouseItemClient.allocateWarehouse(order.getOrderId());

        //request for payment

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
    public OrderDTO updateOrderPayment(long orderId, long paymentId) {
        Payment payment = paymentRepository.getReferenceById(paymentId);
        Order order = orderRepository.getReferenceById(orderId);
        if(orderId != payment.getOrder().getOrderId()) {
            throw new RuntimeException("this payment don't belong to this order");
        }
        if(payment.getPaymentStatus() != PaymentEnum.PaymentStatus.REQUESTED) {
            throw new InvalidPaymentStatusException();
        }
        if(order.getOrderStatus() != OrderEnum.OrderStatus.STOCK_CHECKED) {
            throw new InvalidPaymentStatusException();
        }
        order.setPayment(payment);
        order.setOrderStatus(OrderEnum.OrderStatus.WAITING_PAYMENT);
        return new OrderDTO(orderRepository.save(order));
    }

    @Transactional
    public OrderDTO updateOrderDelivery(long orderId, long deliveryId) {
        Delivery delivery = deliveryRepository.getReferenceById(deliveryId);
        Order order = orderRepository.getReferenceById(orderId);
        if(orderId != delivery.getOrder().getOrderId()) {
            throw new RuntimeException("this delivery don't belong to this order");
        }
        if(delivery.getDeliveryStatus() != DeliveryEnum.DeliveryStatus.REQUESTED) {
            throw new InvalidDeliveryStatusException();
        }
        if(order.getOrderStatus() != OrderEnum.OrderStatus.PAYMENT_COMPLETE) {
            throw new InvalidPaymentStatusException();
        }
        order.setDelivery(delivery);
        order.setOrderStatus(OrderEnum.OrderStatus.WAITING_DELIVERY);
        return new OrderDTO(orderRepository.save(order));
    }

    @Transactional
    public OrderDTO updateEmail(long orderId, long emailId) {
        Email email = emailRepository.getReferenceById(emailId);
        Order order = orderRepository.getReferenceById(orderId);
        if(orderId != email.getOrder().getOrderId()) {
            throw new RuntimeException("this email don't belong to this order");
        }
        if(email.getEmailStatus() != EmailEnum.EmailStatus.REQUESTED) {
            throw new InvalidEmailStatusException();
        }
        order.setEmail(email);
        return new OrderDTO(orderRepository.save(order));
    }

    @Transactional
    public OrderDTO updateOrderStatus(long orderId, OrderEnum.OrderStatus orderStatus){
        Order order = orderRepository.getReferenceById(orderId);
        order.setOrderStatus(orderStatus);
        return new OrderDTO(orderRepository.save(order));
    }

    //TODO: cancel order when delivery is before shipping
    @Transactional
    public OrderDTO cancelOrder(long customerId, long orderId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        Order order = orderRepository.findByOrderIdAndCustomer(orderId, customer)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        if(order.getOrderStatus() == OrderEnum.OrderStatus.WAITING_DELIVERY) {
            throw new InvalidOrderStatusException();
        }
        if(order.getOrderStatus() == OrderEnum.OrderStatus.SHIPPING) {
            throw new InvalidOrderStatusException();
        }
        if(order.getOrderStatus() == OrderEnum.OrderStatus.COMPLETE) {
            throw new InvalidOrderStatusException();
        }
        if(order.getOrderStatus() == OrderEnum.OrderStatus.CANCELLED) {
            throw new InvalidOrderStatusException();
        }
        if(order.getOrderStatus() == OrderEnum.OrderStatus.FAILED) {
            throw new InvalidOrderStatusException();
        }
        order.setOrderStatus(OrderEnum.OrderStatus.CANCELLED);
        return new OrderDTO(orderRepository.save(order));
    }

}
