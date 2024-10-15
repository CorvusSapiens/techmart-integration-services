package com.comp5348.Practice_06_Group_06.service;

import com.comp5348.Practice_06_Group_06.dto.WarehouseDTO;
import com.comp5348.Practice_06_Group_06.model.Item;
import com.comp5348.Practice_06_Group_06.model.Order;
import com.comp5348.Practice_06_Group_06.model.Warehouse;
import com.comp5348.Practice_06_Group_06.model.WarehouseItem;
import com.comp5348.Practice_06_Group_06.repository.OrderRepository;
import com.comp5348.Practice_06_Group_06.repository.WarehouseItemRepository;
import com.comp5348.Practice_06_Group_06.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final WarehouseItemRepository warehouseItemRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public WarehouseService(WarehouseRepository warehouseRepository, WarehouseItemRepository warehouseItemRepository, OrderRepository orderRepository) {
        this.warehouseRepository = warehouseRepository;
        this.warehouseItemRepository = warehouseItemRepository;
        this.orderRepository = orderRepository;
    }

    // Check the stock of item in all warehouses
    @Transactional
    public int calculateTotalStock(Item item){
        List<WarehouseItem> warehouseItems = warehouseItemRepository.findByItem(item);

        int totalStock = warehouseItems.stream().mapToInt(WarehouseItem::getAmount).sum();

        return totalStock;
    }

    // When one warehouse can complete the order
    @Transactional
    public WarehouseDTO findWarehouseForCompleteOrder(Long orderId){
        Order order = orderRepository.getReferenceById(orderId);
        for(Warehouse warehouse: warehouseRepository.findAll()){
            boolean canFulfillOrder = true;
            WarehouseItem warehouseItem = warehouseItemRepository.findByWarehouseAndItem(warehouse, order.getItem());
            if(warehouseItem == null || warehouseItem.getAmount() < order.getItemAmount()){
                canFulfillOrder = false;
            }
            if(canFulfillOrder) {
                return new WarehouseDTO();
            }
        }
        return null;
    }

    // When multiple warehouses can complete the order
    @Transactional
    public WarehouseDTO findWarehousesForPartialOrder(Long orderId){
        Map<Warehouse, Integer> warehouseAllocation = new HashMap<>();
        Order order = orderRepository.getReferenceById(orderId);
        int remainingAmount = order.getItemAmount();
        List<WarehouseItem> availableWarehouseItems = warehouseItemRepository.findByItem(order.getItem());
        for(WarehouseItem warehouseItem: availableWarehouseItems){
            if (remainingAmount <= 0){
                break;
            }

            int availableAmount = warehouseItem.getAmount();
            int allocateAmount = Math.min(availableAmount, remainingAmount);

            remainingAmount -= allocateAmount;

            WarehouseDTO warehouseDTO = new WarehouseDTO();
            warehouseDTO.setId(warehouseItem.getWarehouse().getWarehouseId());

            warehouseAllocation.put(warehouseItem.getWarehouse(), allocateAmount);
        }

        if(remainingAmount > 0){
            throw new RuntimeException("Unable to fulfill order, insufficient stock for item: " + order.getItem().getItemName());
        }

        WarehouseDTO warehouseDTO = new WarehouseDTO();
        warehouseDTO.setWarehouseAllocation(warehouseAllocation);

        return warehouseDTO;
    }

    public WarehouseDTO allocateWarehouse(Long orderId) {
        WarehouseDTO warehouseDTO = findWarehouseForCompleteOrder(orderId);

        if (warehouseDTO != null) {
            allocateFromSingleWarehouse(orderRepository.getReferenceById(orderId), warehouseDTO);
            return warehouseDTO;
        } else {
            WarehouseDTO partialWarehouseDTO = findWarehousesForPartialOrder(orderId);
            allocateFromMultipleWarehouses(orderRepository.getReferenceById(orderId), partialWarehouseDTO.getWarehouseAllocation());
            return partialWarehouseDTO;
        }
    }

    private void allocateFromSingleWarehouse(Order order, WarehouseDTO warehouseDTO) {
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseDTO.getId());
        WarehouseItem warehouseItem = warehouseItemRepository.findByWarehouseAndItem(warehouse, order.getItem());
        warehouseItem.setAmount(warehouseItem.getAmount() - order.getItemAmount());
        warehouseItemRepository.save(warehouseItem);
    }

    private void allocateFromMultipleWarehouses(Order order, Map<Warehouse, Integer> warehouseAllocation) {
        Item item = order.getItem();

        for (Map.Entry<Warehouse, Integer> warehouseEntry : warehouseAllocation.entrySet()) {
            Warehouse warehouse = warehouseEntry.getKey();
            int allocatedAmount = warehouseEntry.getValue();

            WarehouseItem warehouseItem = warehouseItemRepository.findByWarehouseAndItem(warehouse, item);
            warehouseItem.setAmount(warehouseItem.getAmount() - allocatedAmount);

            warehouseItemRepository.save(warehouseItem);
        }
    }
}
