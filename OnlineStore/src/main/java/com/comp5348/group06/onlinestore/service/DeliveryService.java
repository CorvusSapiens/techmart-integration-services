package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.DeliveryDTO;
import com.comp5348.group06.onlinestore.dto.OrderDTO;
import com.comp5348.group06.onlinestore.errors.CustomerNotFoundException;
import com.comp5348.group06.onlinestore.errors.OrderNotFoundException;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.DeliveryRepository;
import com.comp5348.group06.onlinestore.repository.ItemRepository;
import com.comp5348.group06.onlinestore.repository.OrderRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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

}
