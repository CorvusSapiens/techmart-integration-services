package com.comp5348.Practice_06_Group_06.service;

import com.comp5348.Practice_06_Group_06.dto.DeliveryDTO;
import com.comp5348.Practice_06_Group_06.dto.WarehouseDTO;
import com.comp5348.Practice_06_Group_06.model.Delivery;
import com.comp5348.Practice_06_Group_06.model.Item;
import com.comp5348.Practice_06_Group_06.model.Order;
import com.comp5348.Practice_06_Group_06.model.Warehouse;
import com.comp5348.Practice_06_Group_06.repository.DeliveryRepository;
import com.comp5348.Practice_06_Group_06.repository.ItemRepository;
import com.comp5348.Practice_06_Group_06.repository.OrderRepository;
import com.comp5348.Practice_06_Group_06.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class DeliveryService {
    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseService warehouseService;

    public DeliveryService(DeliveryRepository deliveryRepository, OrderRepository orderRepository, ItemRepository itemRepository, WarehouseRepository warehouseRepository, WarehouseService warehouseService) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.warehouseRepository = warehouseRepository;
        this.warehouseService = warehouseService;
    }

    @Transactional
    public DeliveryDTO sendDeliveryRequest(Long orderId){
        Order order = orderRepository.getReferenceById(orderId);
        Item item = itemRepository.getReferenceById(order.getItem().getItemId());
        WarehouseDTO warehouse = warehouseService.allocateWarehouse(orderId);

        Delivery delivery = new Delivery("Delivery processing.");
        deliveryRepository.save(delivery);

        boolean deliverySuccess = sendRequestToDeliveryCo(order, item, warehouse);

        if (deliverySuccess) {
            delivery.setDeliveryStatus("Delivery confirmed, items ready for pickup.");
        } else {
            delivery.setDeliveryStatus("Delivery failed, retry required.");
            throw new RuntimeException("Failed to notify DeliveryCo for order: " + orderId);
        }
        deliveryRepository.save(delivery);

        return new DeliveryDTO(delivery);
    }

    private boolean sendRequestToDeliveryCo(Order order, Item item, WarehouseDTO warehouseDTO){
        try {
            System.out.println("Sending delivery request to DeliveryCo: Order ID: " + order.getOrderId()
                    + ", Item: " + item.getItemName() + ", Amount: " + order.getItemAmount()
                    + ", Warehouses: " + warehouseDTO.getId());
            return true;
        } catch (Exception e) {
            System.err.println("Error notifying DeliveryCo: " + e.getMessage());
            return false;
        }
    }
}
