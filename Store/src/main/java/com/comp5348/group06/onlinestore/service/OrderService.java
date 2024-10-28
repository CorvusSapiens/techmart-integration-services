package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.Config.RabbitDeliveryStatusConfig;
import com.comp5348.group06.onlinestore.Config.RabbitOrderStatusConfig;
import com.comp5348.group06.onlinestore.Config.RabbitPaymentStatusConfig;
import com.comp5348.group06.onlinestore.controller.DeliveryController;
import com.comp5348.group06.onlinestore.controller.OrderController;
import com.comp5348.group06.onlinestore.controller.PaymentController;
import com.comp5348.group06.onlinestore.dto.OrderDTO;
import com.comp5348.group06.onlinestore.errors.*;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.*;
import com.comp5348.group06.onlinestore.status.DeliveryEnum;
import com.comp5348.group06.onlinestore.status.OrderEnum;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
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
        CustomerOrder customerOrder = new CustomerOrder(customer,item, itemAmount, cardNumber, shippingAddress);
        customerOrder = orderRepository.save(customerOrder);

        //check stock availability
        boolean isAvailable = warehouseItemService.checkTotalStock(itemId, customerOrder.getOrderId());
        if (!isAvailable) {
            throw new InsufficientStockException(itemId);
        }
        //allocate warehouse
        List<Delivery> deliveries = warehouseItemService.allocateWarehouse(customerOrder.getOrderId());
        customerOrder.setDeliveries(deliveries);
        updateOrderStatus(customerOrder.getOrderId(), OrderEnum.OrderStatus.STOCK_CHECKED);
        sendOrderStatus(customerOrder.getOrderId(), "STOCK_CHECKED");
        return new OrderDTO(orderRepository.save(customerOrder));

        //request for payment
    }

    @Transactional
    public List<OrderDTO> findAllByCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        List<CustomerOrder> customerOrders = orderRepository.findAllByCustomer(customer);
        if (customerOrders.isEmpty()) {
            throw new RuntimeException("Could not find customer " + customerId + " or this customer has on order");
        }
        ArrayList<OrderDTO> orderDTOS = new ArrayList<>();
        for (CustomerOrder customerOrder : customerOrders) {
            orderDTOS.add(new OrderDTO(customerOrder));
        }
        return orderDTOS;
    }

    @Transactional
    public OrderDTO findOneByCustomer (Long orderId, Long customerId){
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        CustomerOrder customerOrder = orderRepository.findByOrderIdAndCustomer(orderId, customer)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return new OrderDTO(customerOrder);
    }

    @Transactional
    public OrderDTO updateOrderPayment(long orderId, long paymentId) {
        Payment payment = paymentRepository.getReferenceById(paymentId);
        CustomerOrder customerOrder = orderRepository.getReferenceById(orderId);
        if(orderId != payment.getCustomerOrder().getOrderId()) {
            throw new RuntimeException("this payment don't belong to this customerOrder");
        }
        if(payment.getPaymentStatus() != PaymentEnum.PaymentStatus.REQUESTED) {
            throw new InvalidPaymentStatusException();
        }
        if(customerOrder.getOrderStatus() != OrderEnum.OrderStatus.STOCK_CHECKED) {
            throw new InvalidPaymentStatusException();
        }
        customerOrder.setPayment(payment);
        customerOrder.setOrderStatus(OrderEnum.OrderStatus.WAITING_PAYMENT);
        return new OrderDTO(orderRepository.save(customerOrder));
    }

    @Transactional
    public OrderDTO updateOrderDelivery(long orderId, long deliveryId) {
        Delivery delivery = deliveryRepository.getReferenceById(deliveryId);
        CustomerOrder customerOrder = orderRepository.getReferenceById(orderId);
        if(orderId != delivery.getCustomerOrder().getOrderId()) {
            throw new RuntimeException("this delivery don't belong to this customerOrder");
        }
        if(delivery.getDeliveryStatus() != DeliveryEnum.DeliveryStatus.REQUESTED) {
            throw new InvalidDeliveryStatusException();
        }
        if(customerOrder.getOrderStatus() != OrderEnum.OrderStatus.PAYMENT_COMPLETE) {
            throw new InvalidPaymentStatusException();
        }
        customerOrder.setDelivery(delivery);
        customerOrder.setOrderStatus(OrderEnum.OrderStatus.WAITING_DELIVERY);
        return new OrderDTO(orderRepository.save(customerOrder));
    }

    @Transactional
    public OrderDTO updateOrderStatus(long orderId, OrderEnum.OrderStatus orderStatus){
        CustomerOrder customerOrder = orderRepository.getReferenceById(orderId);
        customerOrder.setOrderStatus(orderStatus);
        return new OrderDTO(orderRepository.save(customerOrder));
    }

    //TODO: cancel order when delivery is before shipping
    @Transactional
    public OrderDTO cancelOrder(long customerId, long orderId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        CustomerOrder customerOrder = orderRepository.findByOrderIdAndCustomer(orderId, customer)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        if(customerOrder.getOrderStatus() == OrderEnum.OrderStatus.WAITING_DELIVERY) {
            throw new InvalidOrderStatusException();
        }
        if(customerOrder.getOrderStatus() == OrderEnum.OrderStatus.SHIPPING) {
            throw new InvalidOrderStatusException();
        }
        if(customerOrder.getOrderStatus() == OrderEnum.OrderStatus.COMPLETE) {
            throw new InvalidOrderStatusException();
        }
        if(customerOrder.getOrderStatus() == OrderEnum.OrderStatus.CANCELLED) {
            throw new InvalidOrderStatusException();
        }
        if(customerOrder.getOrderStatus() == OrderEnum.OrderStatus.FAILED) {
            throw new InvalidOrderStatusException();
        }
        customerOrder.setOrderStatus(OrderEnum.OrderStatus.CANCELLED);
        return new OrderDTO(orderRepository.save(customerOrder));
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
            CustomerOrder customerOrder = payment.getCustomerOrder();
            String status = String.valueOf(statusMessage.paymentStatus);
            if ("PENDING".equalsIgnoreCase(status)){
                updateOrderPayment(customerOrder.getOrderId(),payment.getPaymentId());
            } else if ("SUCCESS".equalsIgnoreCase(status)) {
                updateOrderStatus(customerOrder.getOrderId(), OrderEnum.OrderStatus.PAYMENT_COMPLETE);
            } else {
                updateOrderStatus(customerOrder.getOrderId(), OrderEnum.OrderStatus.FAILED);
            }
            sendOrderStatus(customerOrder.getOrderId(), String.valueOf(customerOrder.getOrderStatus()));
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to PaymentStatusMessage", e);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitDeliveryStatusConfig.DELIVERY_STATUS_QUEUE)
    public void receiveOrderMessage(String message) {
        try {
            DeliveryController.DeliveryStatusMessage statusMessage = objectMapper.readValue(message, DeliveryController.DeliveryStatusMessage.class);
            CustomerOrder customerOrder = orderRepository.getReferenceById(statusMessage.orderId);
            String status = String.valueOf(statusMessage.deliveryStatus);
            if ("PENDING".equalsIgnoreCase(status) || "PICKED_UP".equalsIgnoreCase(status)){
                if (customerOrder.getOrderStatus() == OrderEnum.OrderStatus.PAYMENT_COMPLETE) {
                    updateOrderStatus(customerOrder.getOrderId(), OrderEnum.OrderStatus.WAITING_DELIVERY);
                }
            } else if("SHIPPING".equalsIgnoreCase(status)) {
                if (customerOrder.getOrderStatus() == OrderEnum.OrderStatus.WAITING_DELIVERY) {
                    updateOrderStatus(customerOrder.getOrderId(), OrderEnum.OrderStatus.SHIPPING);
                }
                throw new InvalidDeliveryStatusException();
            }else if("COMPLETE".equalsIgnoreCase(status)) {
                if (customerOrder.getOrderStatus() == OrderEnum.OrderStatus.WAITING_DELIVERY) {
                    updateOrderStatus(customerOrder.getOrderId(), OrderEnum.OrderStatus.COMPLETE);
                }
                throw new InvalidDeliveryStatusException();
            }else {
                updateOrderStatus(customerOrder.getOrderId(), OrderEnum.OrderStatus.FAILED);
            }
            sendOrderStatus(customerOrder.getOrderId(), String.valueOf(customerOrder.getOrderStatus()));
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to DeliveryStatusMessage", e);
        }
    }

}
