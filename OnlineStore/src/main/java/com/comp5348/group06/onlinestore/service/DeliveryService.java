package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.Config.RabbitDeliveryConfig;
import com.comp5348.group06.onlinestore.Config.RabbitOrderStatusConfig;
import com.comp5348.group06.onlinestore.Config.RabbitPaymentStatusConfig;
import com.comp5348.group06.onlinestore.client.BankClient;
import com.comp5348.group06.onlinestore.client.DeliveryClient;
import com.comp5348.group06.onlinestore.controller.DeliveryController;
import com.comp5348.group06.onlinestore.controller.OrderController;
import com.comp5348.group06.onlinestore.controller.PaymentController;
import com.comp5348.group06.onlinestore.dto.DeliveryDTO;
import com.comp5348.group06.onlinestore.errors.CustomerNotFoundException;
import com.comp5348.group06.onlinestore.errors.InvalidDeliveryStatusException;
import com.comp5348.group06.onlinestore.errors.OrderNotFoundException;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.*;
import com.comp5348.group06.onlinestore.status.DeliveryEnum;
import com.comp5348.group06.onlinestore.status.OrderEnum;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class DeliveryService {
    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final WarehouseRepository warehouseRepository;

    private final ObjectMapper objectMapper;
    private RabbitTemplate rabbitTemplate;
    private final DeliveryClient deliveryClient;

    public DeliveryService(DeliveryRepository deliveryRepository, OrderRepository orderRepository, ItemRepository itemRepository,
                           WarehouseRepository warehouseRepository, WarehouseService warehouseService, PaymentRepository paymentRepository, ObjectMapper objectMapper, RabbitTemplate rabbitTemplate, BankClient bankClient, DeliveryClient deliveryClient) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.warehouseRepository = warehouseRepository;

        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.deliveryClient = deliveryClient;
    }

    // TODO: create delivery
    @Transactional
    public DeliveryDTO createDelivery(Long orderId, int deliveryAmount, Long warehouseId){
        Order order = orderRepository.getReferenceById(orderId);
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        Delivery delivery = new Delivery(order, deliveryAmount, warehouse);
        deliveryRepository.save(delivery);
        // TODO: send to external serivce
        return new DeliveryDTO(delivery);
    }

    @Transactional
    public List<DeliveryDTO> findAllByOrder(Long deliveryId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        List<Delivery> deliveries = deliveryRepository.findAllByOrder(order);
        if (deliveries.isEmpty()) {
            throw new RuntimeException("Could not find deliveries by this order " + orderId);
        }
        ArrayList<DeliveryDTO> deliveryDTOS = new ArrayList<>();
        for (Delivery delivery : deliveries) {
            deliveryDTOS.add(new DeliveryDTO(delivery));
        }
        return deliveryDTOS;
    }

    @Transactional
    public DeliveryDTO getOneByOrder(Long id, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        Delivery delivery = deliveryRepository.findByDeliveryIdAndOrder(id,order)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        return new DeliveryDTO(delivery);
    }

    @Transactional
    public DeliveryDTO updateDeliveryId (long deliveryId, long externalId) {
        Delivery delivery = deliveryRepository.getReferenceById(deliveryId);
        if(delivery.getDeliveryStatus() == DeliveryEnum.DeliveryStatus.REQUESTED){
            delivery.setExternalDeliveryId(externalId);
            delivery.setDeliveryStatus(DeliveryEnum.DeliveryStatus.PICKED_UP);
            return new DeliveryDTO(deliveryRepository.save(delivery));
        }
        throw new InvalidDeliveryStatusException();
    }

    @Transactional
    public DeliveryDTO updateDeliveryStatus(long deliveryId, DeliveryEnum.DeliveryStatus status){
        Delivery delivery = deliveryRepository.getReferenceById(deliveryId);
        if(delivery.getDeliveryStatus() == DeliveryEnum.DeliveryStatus.PICKED_UP) {
            delivery.setDeliveryStatus(status);
            return new DeliveryDTO(deliveryRepository.save(delivery));
        }
        throw new InvalidDeliveryStatusException();
    }

    //RabbitMQ

    public void sendDeliveryStatus(long orderId, String status) {
        DeliveryController.DeliveryStatusMessage statusMessage = new DeliveryController.DeliveryStatusMessage();
        statusMessage.orderId = orderId;
        statusMessage.deliveryStatus = status;
        String message = convertToJson(statusMessage);
        rabbitTemplate.convertAndSend(RabbitOrderStatusConfig.ORDER_EXCHANGE, RabbitOrderStatusConfig.ORDER_ROUTING_KEY, message);
    }

    private String convertToJson(DeliveryController.DeliveryStatusMessage statusMessage) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(statusMessage);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert DeliveryStatusMessage to JSON", e);
        }
    }

    //send request
    @Transactional
    @RabbitListener(queues = RabbitOrderStatusConfig.ORDER_QUEUE)
    public void receiveOrderStatusMessage(String message) {
        try {
            OrderController.OrderStatusMessage statusMessage = objectMapper.readValue(message, OrderController.OrderStatusMessage.class);
            Order order = orderRepository.getReferenceById(statusMessage.orderId);
            String status = String.valueOf(statusMessage.orderStatus);
            Collection<Delivery> deliveries = order.getDeliveries();
            if ("PAYMENT_COMPLETE".equalsIgnoreCase(status)){
                Collection<DeliveryController.SingleDeliveryRequest> singleDeliveryRequests = new ArrayList<>();
                for(Delivery delivery : deliveries) {
                    DeliveryController.SingleDeliveryRequest singleDeliveryRequest = new DeliveryController.SingleDeliveryRequest();
                    singleDeliveryRequest.deliveryId = delivery.getDeliveryId();
                    singleDeliveryRequest.warehouseName = delivery.getWarehouse().getWarehouseName();
                    singleDeliveryRequest.itemName = order.getItem().getName();
                    singleDeliveryRequest.itemAmount = order.getItemAmount();
                    singleDeliveryRequests.add(singleDeliveryRequest);
                }
                DeliveryController.DeliveryRequest deliveryRequest = new DeliveryController.DeliveryRequest();
                deliveryRequest.orderId = order.getOrderId();
                deliveryRequest.requests = singleDeliveryRequests;
                deliveryClient.sendDeliveryRequest(deliveryRequest);
            }
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to PaymentStatusMessage", e);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitDeliveryConfig.DELIVERY_QUEUE)
    public void receiveOrderMessage(String message) {
        try {
            DeliveryController.DeliveryResponse statusMessage = objectMapper.readValue(message, DeliveryController.DeliveryResponse.class);
            Delivery delivery = deliveryRepository.getReferenceById(statusMessage.deliveryId);
            String status = String.valueOf(statusMessage.deliveryStatus);
            if ("PENDING".equalsIgnoreCase(status)){
                updateDeliveryId(delivery.getDeliveryId(),statusMessage.externalId);
            }else if("PICKED_UP".equalsIgnoreCase(status)){
                if (delivery.getDeliveryStatus() == DeliveryEnum.DeliveryStatus.PENDING) {
                    updateDeliveryStatus(delivery.getDeliveryId(), DeliveryEnum.DeliveryStatus.PICKED_UP);
                }
                throw new InvalidDeliveryStatusException();
            }else if("SHIPPING".equalsIgnoreCase(status)) {
                if (delivery.getDeliveryStatus() == DeliveryEnum.DeliveryStatus.PICKED_UP) {
                    updateDeliveryStatus(delivery.getDeliveryId(), DeliveryEnum.DeliveryStatus.SHIPPING);
                }
                throw new InvalidDeliveryStatusException();
            }else if("COMPLETE".equalsIgnoreCase(status)) {
                if (delivery.getDeliveryStatus() == DeliveryEnum.DeliveryStatus.SHIPPING) {
                    updateDeliveryStatus(delivery.getDeliveryId(), DeliveryEnum.DeliveryStatus.COMPLETE);
                }
                throw new InvalidDeliveryStatusException();
            }else {
                updateDeliveryStatus(delivery.getDeliveryId(), DeliveryEnum.DeliveryStatus.LOST);
            }
            sendDeliveryStatus(delivery.getOrder().getOrderId(), String.valueOf(delivery.getDeliveryStatus()));
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to DeliveryResponse", e);
        }
    }

}
