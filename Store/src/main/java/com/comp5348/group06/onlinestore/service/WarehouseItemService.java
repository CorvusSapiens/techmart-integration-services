package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.Config.RabbitOrderStatusConfig;
import com.comp5348.group06.onlinestore.controller.OrderController;
import com.comp5348.group06.onlinestore.dto.*;
import com.comp5348.group06.onlinestore.errors.InsufficientStockException;
import com.comp5348.group06.onlinestore.errors.ItemNotFoundException;
import com.comp5348.group06.onlinestore.errors.WarehouseItemNotFoundException;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.*;
import com.comp5348.group06.onlinestore.status.WarehouseEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class WarehouseItemService {
    private final WarehouseItemRepository warehouseItemRepository;
    private final WarehouseRepository warehouseRepository;
    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final WarehouseService warehouseService;

    private final ObjectMapper objectMapper;
    private RabbitTemplate rabbitTemplate;

    public WarehouseItemService(WarehouseRepository warehouseRepository, WarehouseItemRepository warehouseItemRepository, ItemRepository itemRepository, OrderRepository orderRepository, DeliveryRepository deliveryRepository, WarehouseService warehouseService, ObjectMapper objectMapper, RabbitTemplate rabbitTemplate) {
        this.warehouseItemRepository = warehouseItemRepository;
        this.warehouseRepository = warehouseRepository;
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        this.warehouseService = warehouseService;
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public WarehouseItemDTO createWarehouseItem (long warehouseId, long itemId, int stock){
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        Item item = itemRepository.getReferenceById(itemId);
        WarehouseItem warehouseItem = new WarehouseItem(warehouse, item, stock);
        warehouseItem = warehouseItemRepository.save(warehouseItem);
        return new WarehouseItemDTO(warehouseItem);
    }

    //TODO: findAllByWarehouse
    @Transactional
    public List<WarehouseItemDTO> findAllByWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        List<WarehouseItem> warehouseItems = warehouseItemRepository.findAllByWarehouse(warehouse);
        if (warehouseItems.isEmpty()) {
            throw new RuntimeException("Could not find warehouse " + warehouseId + " or this warehouse has on item");
        }
        List<WarehouseItemDTO> warehouseItemDTOS = new ArrayList<>();
        for (WarehouseItem warehouseItem : warehouseItems) {
            warehouseItemDTOS.add(new WarehouseItemDTO(warehouseItem));
        }
        return warehouseItemDTOS;
    }

    @Transactional
    public WarehouseItemDTO findOneByWarehouse (Long itemId, Long warehouseId){
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        Item item = itemRepository.getReferenceById(itemId);
        WarehouseItem warehouseItem = warehouseItemRepository.findByItemAndWarehouse(item, warehouse)
                .orElseThrow(() -> new WarehouseItemNotFoundException(itemId));
        return new WarehouseItemDTO(warehouseItem);
    }

    @Transactional
    public int getTotalStock (Long itemId) {
        int totalStock = 0;
        Item item = itemRepository.getReferenceById(itemId);
        List<WarehouseItem> warehouseItems = warehouseItemRepository.findAllByItem(item);
        for (WarehouseItem warehouseItem : warehouseItems) {
            totalStock += warehouseItem.getStock();
        }
        return totalStock;
    }

    @Transactional
    public int getSingleStock (Long itemId, Long warehouseId) {
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        Item item = itemRepository.getReferenceById(itemId);
        WarehouseItem warehouseItem = warehouseItemRepository.findByItemAndWarehouse(item, warehouse)
                .orElseThrow(() -> new WarehouseItemNotFoundException(warehouseId));
        int stock = warehouseItem.getStock();
        return stock;
    }

    @GetMapping("/checkStock")
    @Transactional
    public boolean checkTotalStock (@RequestParam("itemId") Long itemId, @RequestParam("orderId") Long orderId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
        CustomerOrder customerOrder = orderRepository.getReferenceById(orderId);
        int orderAmount = customerOrder.getItemAmount();
        int totalStock = item.getTotalStock();
        if(orderAmount < totalStock) {
            return true;
        }
        return false;
    }

    @Transactional
    public ItemDTO updateTotalStock(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
        int stock = getTotalStock(itemId);
        item.setTotalStock(stock);
        return new ItemDTO(item);
    }

    @Transactional
    public WarehouseItemDTO updateSingleStockAfterOrder (Long itemId, Long warehouseId, int soldStock) {
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        Item item = itemRepository.getReferenceById(itemId);
        WarehouseItem warehouseItem = warehouseItemRepository.findByItemAndWarehouse(item, warehouse)
                .orElseThrow(() -> new WarehouseItemNotFoundException(itemId));
        int newStock = warehouseItem.getStock() - soldStock;
        warehouseItem.setStock(newStock);
        return new WarehouseItemDTO(warehouseItemRepository.save(warehouseItem));
    }

    @Transactional
    public ItemDTO updateTotalStockAfterOrder (Long itemId, int soldStock) {
        Item item = itemRepository.getReferenceById(itemId);
        int newTotalStock = item.getTotalStock() - soldStock;
        item.setTotalStock(newTotalStock);
        new ItemDTO(itemRepository.save(item));
        return new ItemDTO(itemRepository.save(item));
    }

    @Transactional
    public void updateStockAfterOrder(long orderId){
        CustomerOrder customerOrder = orderRepository.getReferenceById(orderId);
        Collection<Delivery> deliveries = customerOrder.getDeliveries();
        for (Delivery delivery : deliveries){
            updateSingleStockAfterOrder(customerOrder.getItem().getItemId(), delivery.getWarehouse().getWarehouseId(), delivery.getDeliveryAmount());
        }
        updateTotalStockAfterOrder(customerOrder.getOrderId(), customerOrder.getItemAmount());
    }


    public List<Delivery> allocateWarehouse(Long orderId) {
        CustomerOrder customerOrder = orderRepository.getReferenceById(orderId);
        Item item = customerOrder.getItem();
        int amount = customerOrder.getItemAmount();
        List<Delivery> deliveries = new ArrayList<>();
        List<Warehouse> allWarehouses = warehouseRepository.findAll();

        for (Warehouse warehouse : allWarehouses) {
            WarehouseItem warehouseItem = warehouseItemRepository.findByItemAndWarehouse(item, warehouse)
                    .orElseThrow( () -> new WarehouseItemNotFoundException(item.getItemId()));
            int stock = warehouseItem.getStock();
            if (stock >= amount) {
                warehouseService.updateWarehouseStatus(warehouse.getWarehouseId(), WarehouseEnum.WarehouseStatus.STOCK_CHECKED);
                deliveries.add(new Delivery(customerOrder, amount, warehouse));
                return deliveries;
            }
        }
        int temp = 0;
        for (Warehouse warehouse : allWarehouses) {
            WarehouseItem warehouseItem = warehouseItemRepository.findByItemAndWarehouse(item, warehouse)
                    .orElseThrow( () -> new WarehouseItemNotFoundException(item.getItemId()));
            int stock = warehouseItem.getStock();
            if(stock == 0) {
                continue;
            }
            if((temp + stock) < amount) {
                warehouseService.updateWarehouseStatus(warehouse.getWarehouseId(), WarehouseEnum.WarehouseStatus.STOCK_CHECKED);
                deliveries.add(new Delivery(customerOrder, stock, warehouse));
                temp += stock;
            }else {
                warehouseService.updateWarehouseStatus(warehouse.getWarehouseId(), WarehouseEnum.WarehouseStatus.STOCK_CHECKED);
                deliveries.add(new Delivery(customerOrder, amount-temp, warehouse));
                temp = amount;
            }
            if(temp == amount) {
                return deliveries;
            }
        }
        throw new InsufficientStockException(item.getItemId());
    }

    @Transactional
    @RabbitListener(queues = RabbitOrderStatusConfig.ORDER_QUEUE)
    public void receiveOrderStatusMessage(String message) {
        try {
            OrderController.OrderStatusMessage statusMessage = objectMapper.readValue(message, OrderController.OrderStatusMessage.class);
            CustomerOrder customerOrder = orderRepository.getReferenceById(statusMessage.orderId);
            Payment payment = customerOrder.getPayment();
            String status = String.valueOf(statusMessage.orderStatus);
            if("WAITING_DELIVERY".equalsIgnoreCase(status)){
                updateStockAfterOrder(customerOrder.getOrderId());
            }
        }catch (Exception e){
            throw new RuntimeException("Failed to convert JSON to OrderStatusMessage", e);
        }
    }

}

