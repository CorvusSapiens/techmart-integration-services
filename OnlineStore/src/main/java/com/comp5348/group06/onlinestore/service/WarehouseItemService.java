package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.WarehouseItemDTO;
import com.comp5348.group06.onlinestore.errors.WarehouseItemNotFoundException;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.ItemRepository;
import com.comp5348.group06.onlinestore.repository.OrderRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseItemRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WarehouseItemService {
    private final WarehouseItemRepository warehouseItemRepository;
    private final WarehouseRepository warehouseRepository;
    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public WarehouseItemService(WarehouseRepository warehouseRepository, WarehouseItemRepository warehouseItemRepository, ItemRepository itemRepository, OrderRepository orderRepository) {
        this.warehouseItemRepository = warehouseItemRepository;
        this.warehouseRepository = warehouseRepository;
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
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
        ArrayList<WarehouseItemDTO> warehouseItemDTOS = new ArrayList<>();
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
                .orElseThrow(() -> new WarehouseItemNotFoundException(itemId));
        int stock = warehouseItem.getStock();
        return stock;
    }

    //TODO:updateStock after payment complete

    //TODO: release stock after order cancelled
}
