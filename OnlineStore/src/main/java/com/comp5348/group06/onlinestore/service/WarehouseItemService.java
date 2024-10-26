package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.*;
import com.comp5348.group06.onlinestore.errors.InsufficientStockException;
import com.comp5348.group06.onlinestore.errors.ItemNotFoundException;
import com.comp5348.group06.onlinestore.errors.OrderNotFoundException;
import com.comp5348.group06.onlinestore.errors.WarehouseItemNotFoundException;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.*;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.comp5348.group06.onlinestore.status.WarehouseEnum;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Service
public class WarehouseItemService {
    private final WarehouseItemRepository warehouseItemRepository;
    private final WarehouseRepository warehouseRepository;
    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final WarehouseService warehouseService;

    @Autowired
    public WarehouseItemService(WarehouseRepository warehouseRepository, WarehouseItemRepository warehouseItemRepository, ItemRepository itemRepository, OrderRepository orderRepository, DeliveryRepository deliveryRepository, WarehouseService warehouseService) {
        this.warehouseItemRepository = warehouseItemRepository;
        this.warehouseRepository = warehouseRepository;
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        this.warehouseService = warehouseService;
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
        WarehouseItem warehouseItem = warehouseItemRepository.findByItemIdAndWarehouse(itemId, warehouse)
                .orElseThrow(() -> new WarehouseItemNotFoundException(itemId));
        return new WarehouseItemDTO(warehouseItem);
    }

    @Transactional
    public int getTotalStock (Long itemId) {
        int totalStock = 0;
        List<WarehouseItem> warehouseItems = warehouseItemRepository.findAllByItemId(itemId);
        for (WarehouseItem warehouseItem : warehouseItems) {
            totalStock += warehouseItem.getStock();
        }
        return totalStock;
    }

    @Transactional
    public int getSingleStock (Long itemId, Long warehouseId) {
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        WarehouseItem warehouseItem = warehouseItemRepository.findByItemIdAndWarehouse(itemId, warehouse)
                .orElseThrow(() -> new WarehouseItemNotFoundException(warehouseId));
        int stock = warehouseItem.getStock();
        return stock;
    }

    @GetMapping("/checkStock")
    @Transactional
    public boolean checkTotalStock (@RequestParam("itemId") Long itemId, @RequestParam("orderId") Long orderId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
        Order order = orderRepository.getReferenceById(orderId);
        int orderAmount = order.getItemAmount();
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
        WarehouseItem warehouseItem = warehouseItemRepository.findByItemIdAndWarehouse(itemId, warehouse)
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
    public void updateStockAfterOrder(Long itemId, Long warehouseId, int soldStock){
        updateSingleStockAfterOrder(itemId, warehouseId, soldStock);
        updateTotalStockAfterOrder(itemId, soldStock);
    }

    //TODO: allocate warehouse
    public List<DeliveryDTO> allocateWarehouse(Long orderId) {
        Order order = orderRepository.getReferenceById(orderId);
        Item item = order.getItem();
        int amount = order.getItemAmount();
        List<Delivery> deliveries = new ArrayList<>();
        List<Warehouse> allWarehouses = warehouseRepository.findAll();

        for (Warehouse warehouse : allWarehouses) {
            WarehouseItem warehouseItem = warehouseItemRepository.findByItemIdAndWarehouse(item.getItemId(), warehouse)
                    .orElseThrow( () -> new WarehouseItemNotFoundException(item.getItemId()));
            int stock = warehouseItem.getStock();
            if (stock >= amount) {
                warehouseService.updateWarehouseStatus(warehouse.getWarehouseId(), WarehouseEnum.WarehouseStatus.STOCK_CHECKED);
                deliveries.add(new Delivery(order, amount, warehouse));
                List<DeliveryDTO> deliveryDTOS = new ArrayList<>();
                for (Delivery delivery : deliveries) {
                    deliveryDTOS.add(new DeliveryDTO(delivery));
                }
                return deliveryDTOS;
            }
        }
        int temp = 0;
        for (Warehouse warehouse : allWarehouses) {
            WarehouseItem warehouseItem = warehouseItemRepository.findByItemIdAndWarehouse(item.getItemId(), warehouse)
                    .orElseThrow( () -> new WarehouseItemNotFoundException(item.getItemId()));
            int stock = warehouseItem.getStock();
            if(stock == 0) {
                continue;
            }
            if((temp + stock) < amount) {
                warehouseService.updateWarehouseStatus(warehouse.getWarehouseId(), WarehouseEnum.WarehouseStatus.STOCK_CHECKED);
                deliveries.add(new Delivery(order, stock, warehouse));
                temp += stock;
            }else {
                warehouseService.updateWarehouseStatus(warehouse.getWarehouseId(), WarehouseEnum.WarehouseStatus.STOCK_CHECKED);
                deliveries.add(new Delivery(order, amount-temp, warehouse));
                temp = amount;
            }
            if(temp == amount) {
                List<DeliveryDTO> deliveryDTOS = new ArrayList<>();
                for (Delivery delivery : deliveries) {
                    deliveryDTOS.add(new DeliveryDTO(delivery));
                }
                return deliveryDTOS;
            }
        }
        throw new InsufficientStockException(item.getItemId());
    }
}

