package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.Config.RabbitDeliveryConfig;
import com.comp5348.group06.onlinestore.Config.RabbitDeliveryStatusConfig;
import com.comp5348.group06.onlinestore.Config.RabbitOrderStatusConfig;
import com.comp5348.group06.onlinestore.Config.RabbitPaymentStatusConfig;
import com.comp5348.group06.onlinestore.controller.DeliveryController;
import com.comp5348.group06.onlinestore.controller.OrderController;
import com.comp5348.group06.onlinestore.controller.PaymentController;
import com.comp5348.group06.onlinestore.dto.DeliveryDTO;
import com.comp5348.group06.onlinestore.dto.OrderDTO;
import com.comp5348.group06.onlinestore.errors.*;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.*;
import com.comp5348.group06.onlinestore.status.DeliveryEnum;
import com.comp5348.group06.onlinestore.status.EmailEnum;
import com.comp5348.group06.onlinestore.status.OrderEnum;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.hibernate.mapping.Collection;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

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
    private final WarehouseItemService warehouseItemService;
    private final ObjectMapper objectMapper;
    private RabbitTemplate rabbitTemplate;

    public OrderService(OrderRepository orderRepository, ItemRepository itemRepository,
                        CustomerRepository customerRepository, PaymentRepository paymentRepository, DeliveryRepository deliveryRepository, EmailRepository emailRepository, WarehouseItemService warehouseItemService, ObjectMapper objectMapper, RabbitTemplate rabbitTemplate){
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.customerRepository = customerRepository;
        this.paymentRepository = paymentRepository;
        this.deliveryRepository = deliveryRepository;
        this.emailRepository = emailRepository;
        this.warehouseItemService = warehouseItemService;
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
    }


    @Transactional
    public OrderDTO placeOrder(Long customerId, Long itemId, int itemAmount, int cardNumber, String shippingAddress){
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
        Order order = new Order(customer,item, itemAmount, cardNumber, shippingAddress);
        order = orderRepository.save(order);

        //check stock availability
        boolean isAvailable = warehouseItemService.checkTotalStock(itemId, order.getOrderId());
        if (!isAvailable) {
            throw new InsufficientStockException(itemId);
        }
        //allocate warehouse
        List<Delivery> deliveries = warehouseItemService.allocateWarehouse(order.getOrderId());
        order.setDeliveries(deliveries);
        updateOrderStatus(order.getOrderId(), OrderEnum.OrderStatus.STOCK_CHECKED);
        sendOrderStatus(order.getOrderId(), "STOCK_CHECKED");
        return new OrderDTO(orderRepository.save(order));

        //request for payment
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

    // RabbitMQ

    @Transactional
    public void sendOrderStatus(long orderId, String status) {
        OrderController.OrderStatusMessage statusMessage = new OrderController.OrderStatusMessage();
        statusMessage.orderId = orderId;
        statusMessage.orderStatus = status;
        String message = convertToJson(statusMessage);
        rabbitTemplate.convertAndSend(RabbitOrderStatusConfig.ORDER_EXCHANGE, RabbitOrderStatusConfig.ORDER_ROUTING_KEY, message);
    }

    private String convertToJson(OrderController.OrderStatusMessage statusMessage) {
        try {
            return objectMapper.writeValueAsString(statusMessage);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert OrderStatusMessage to JSON", e);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitPaymentStatusConfig.PAYMENT_STATUS_QUEUE)
    public void receivePaymentStatusMessage(String message) {
        try {
            PaymentController.PaymentStatusMessage statusMessage = objectMapper.readValue(message, PaymentController.PaymentStatusMessage.class);
            Payment payment = paymentRepository.getReferenceById(statusMessage.paymentId);
            Order order = payment.getOrder();
            String status = String.valueOf(statusMessage.paymentStatus);
            if ("PENDING".equalsIgnoreCase(status)){
                updateOrderPayment(order.getOrderId(),payment.getPaymentId());
            } else if ("SUCCESS".equalsIgnoreCase(status)) {
                updateOrderStatus(order.getOrderId(), OrderEnum.OrderStatus.PAYMENT_COMPLETE);
            } else {
                updateOrderStatus(order.getOrderId(), OrderEnum.OrderStatus.FAILED);
            }
            sendOrderStatus(order.getOrderId(), String.valueOf(order.getOrderStatus()));
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to PaymentStatusMessage", e);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitDeliveryStatusConfig.DELIVERY_STATUS_QUEUE)
    public void receiveOrderMessage(String message) {
        try {
            DeliveryController.DeliveryStatusMessage statusMessage = objectMapper.readValue(message, DeliveryController.DeliveryStatusMessage.class);
            Order order = orderRepository.getReferenceById(statusMessage.orderId);
            String status = String.valueOf(statusMessage.deliveryStatus);
            if ("PENDING".equalsIgnoreCase(status) || "PICKED_UP".equalsIgnoreCase(status)){
                if (order.getOrderStatus() == OrderEnum.OrderStatus.PAYMENT_COMPLETE) {
                    updateOrderStatus(order.getOrderId(), OrderEnum.OrderStatus.WAITING_DELIVERY);
                }
            } else if("SHIPPING".equalsIgnoreCase(status)) {
                if (order.getOrderStatus() == OrderEnum.OrderStatus.WAITING_DELIVERY) {
                    updateOrderStatus(order.getOrderId(), OrderEnum.OrderStatus.SHIPPING);
                }
                throw new InvalidDeliveryStatusException();
            }else if("COMPLETE".equalsIgnoreCase(status)) {
                if (order.getOrderStatus() == OrderEnum.OrderStatus.WAITING_DELIVERY) {
                    updateOrderStatus(order.getOrderId(), OrderEnum.OrderStatus.COMPLETE);
                }
                throw new InvalidDeliveryStatusException();
            }else {
                updateOrderStatus(order.getOrderId(), OrderEnum.OrderStatus.FAILED);
            }
            sendOrderStatus(order.getOrderId(), String.valueOf(order.getOrderStatus()));
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to DeliveryStatusMessage", e);
        }
    }

}
