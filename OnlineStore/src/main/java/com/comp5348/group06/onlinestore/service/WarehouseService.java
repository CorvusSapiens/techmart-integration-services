package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.CustomerDTO;
import com.comp5348.group06.onlinestore.dto.WarehouseDTO;
import com.comp5348.group06.onlinestore.dto.WarehouseItemDTO;
import com.comp5348.group06.onlinestore.errors.CustomerNotFoundException;
import com.comp5348.group06.onlinestore.errors.WarehouseItemNotFoundException;
import com.comp5348.group06.onlinestore.errors.WarehouseNotFoundException;
import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.model.Item;
import com.comp5348.group06.onlinestore.model.Warehouse;
import com.comp5348.group06.onlinestore.model.WarehouseItem;
import com.comp5348.group06.onlinestore.repository.OrderRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseItemRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

    //TODO: allocate warehouse


    // When one warehouse can complete the order
    /*@Transactional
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
    }*/

    // When multiple warehouses can complete the order
    /*@Transactional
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
    }*/

    /*public WarehouseDTO allocateWarehouse(Long orderId) {
        WarehouseDTO warehouseDTO = findWarehouseForCompleteOrder(orderId);

        if (warehouseDTO != null) {
            allocateFromSingleWarehouse(orderRepository.getReferenceById(orderId), warehouseDTO);
            return warehouseDTO;
        } else {
            WarehouseDTO partialWarehouseDTO = findWarehousesForPartialOrder(orderId);
            allocateFromMultipleWarehouses(orderRepository.getReferenceById(orderId), partialWarehouseDTO.getWarehouseAllocation());
            return partialWarehouseDTO;
        }
    }*/

    /*private void allocateFromSingleWarehouse(Order order, WarehouseDTO warehouseDTO) {
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseDTO.getId());
        WarehouseItem warehouseItem = warehouseItemRepository.findByWarehouseAndItem(warehouse, order.getItem());
        warehouseItem.setAmount(warehouseItem.getAmount() - order.getItemAmount());
        warehouseItemRepository.save(warehouseItem);
    }*/

    /*private void allocateFromMultipleWarehouses(Order order, Map<Warehouse, Integer> warehouseAllocation) {
        Item item = order.getItem();

        for (Map.Entry<Warehouse, Integer> warehouseEntry : warehouseAllocation.entrySet()) {
            Warehouse warehouse = warehouseEntry.getKey();
            int allocatedAmount = warehouseEntry.getValue();

            WarehouseItem warehouseItem = warehouseItemRepository.findByWarehouseAndItem(warehouse, item);
            warehouseItem.setAmount(warehouseItem.getAmount() - allocatedAmount);

            warehouseItemRepository.save(warehouseItem);
        }
    }*/
}
