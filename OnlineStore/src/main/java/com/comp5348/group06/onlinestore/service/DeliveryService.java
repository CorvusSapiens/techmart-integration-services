package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.DeliveryDTO;
import com.comp5348.group06.onlinestore.errors.CustomerNotFoundException;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.DeliveryRepository;
import com.comp5348.group06.onlinestore.repository.ItemRepository;
import com.comp5348.group06.onlinestore.repository.OrderRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeliveryService {
    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final WarehouseRepository warehouseRepository;

    @Autowired
    public DeliveryService(DeliveryRepository deliveryRepository, OrderRepository orderRepository, ItemRepository itemRepository,
                           WarehouseRepository warehouseRepository, WarehouseService warehouseService) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.warehouseRepository = warehouseRepository;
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
    public DeliveryDTO getDeliveryById(Long id) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        return new DeliveryDTO(delivery);
    }

    /*
     * TODO:
     *  Updates the delivery information based on the response from the external delivery service.
     *  update external deliveryId, delivery status, etc
     *
     * @param ExternalDeliveryResponse response
     * @explain response the response from the external delivery service containing the
     *                 external delivery ID, the internal delivery ID, and the delivery status.
     * @throws ResourceNotFoundException if no delivery is found with the given delivery ID.
     */
    @Transactional
    public void updateDelivery() {
    }

    /*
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

    */
}
