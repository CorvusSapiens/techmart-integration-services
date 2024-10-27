package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.Config.RabbitOrderStatusConfig;
import com.comp5348.group06.onlinestore.controller.OrderController;
import com.comp5348.group06.onlinestore.controller.PaymentController;
import com.comp5348.group06.onlinestore.dto.WarehouseDTO;
import com.comp5348.group06.onlinestore.errors.WarehouseNotFoundException;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.OrderRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseRepository;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.comp5348.group06.onlinestore.status.WarehouseEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;

    private final ObjectMapper objectMapper;
    private final OrderRepository orderRepository;

    public WarehouseService(WarehouseRepository warehouseRepository, ObjectMapper objectMapper, RabbitTemplate rabbitTemplate, OrderRepository orderRepository) {
        this.warehouseRepository = warehouseRepository;
        this.objectMapper = objectMapper;
        this.orderRepository = orderRepository;
    }

    //TODO: solve location
    @Transactional
    public WarehouseDTO createWarehouse (String warehouseName, String location, String address,
                                         String contactNumber, String emailAddress, Integer totalCapacity){
        Warehouse warehouse = new Warehouse(warehouseName, location, address,
                contactNumber, emailAddress, totalCapacity);
        warehouse = warehouseRepository.save(warehouse);
        return new WarehouseDTO(warehouse);
    }

    @Transactional
    public WarehouseDTO getWarehouseById(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new WarehouseNotFoundException(id));
        return new WarehouseDTO(warehouse);
    }

    @Transactional
    public List<WarehouseDTO> getAllWarehouses() {
        List<Warehouse> warehouses = warehouseRepository.findAll();
        ArrayList<WarehouseDTO> warehouseDTOS = new ArrayList<>();
        for (Warehouse warehouse : warehouses) {
            warehouseDTOS.add(new WarehouseDTO(warehouse));
        }
        return warehouseDTOS;
    }

    @Transactional
    public void updateAllWarehouseStatus(long orderId, WarehouseEnum.WarehouseStatus warehouseStatus){
        Order order = orderRepository.getReferenceById(orderId);
        Collection<Delivery> deliveries = order.getDeliveries();
        for (Delivery delivery : deliveries) {
            updateWarehouseStatus(delivery.getWarehouse().getWarehouseId(), warehouseStatus);
        }
    }

    @Transactional
    public WarehouseDTO updateWarehouseStatus(long warehouseId, WarehouseEnum.WarehouseStatus warehouseStatus){
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        warehouse.setWarehouseStatus(warehouseStatus);
        return new WarehouseDTO(warehouseRepository.save(warehouse));
    }

    @Transactional
    @RabbitListener(queues = RabbitOrderStatusConfig.ORDER_QUEUE)
    public void receiveOrderStatusMessage(String message) {
        try {
            OrderController.OrderStatusMessage statusMessage = objectMapper.readValue(message, OrderController.OrderStatusMessage.class);
            Order order = orderRepository.getReferenceById(statusMessage.orderId);
            Payment payment = order.getPayment();
            String status = String.valueOf(statusMessage.orderStatus);
            if("STOCK_CHECKED".equalsIgnoreCase(status) ){
                updateAllWarehouseStatus(order.getOrderId(), WarehouseEnum.WarehouseStatus.STOCK_CHECKED);
            } else if ("PAYMENT_COMPLETE".equalsIgnoreCase(status)) {
                updateAllWarehouseStatus(order.getOrderId(), WarehouseEnum.WarehouseStatus.STOCK_RESERVED);
            } else if ("SHIPPING".equalsIgnoreCase(status)) {
                updateAllWarehouseStatus(order.getOrderId(), WarehouseEnum.WarehouseStatus.PACKED);
            } else {
                updateAllWarehouseStatus(order.getOrderId(), WarehouseEnum.WarehouseStatus.AVAILABLE);
            }
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to OrderStatusMessage", e);
        }
    }

}
