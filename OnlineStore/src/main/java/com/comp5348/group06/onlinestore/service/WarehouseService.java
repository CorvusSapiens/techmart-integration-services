package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.CustomerDTO;
import com.comp5348.group06.onlinestore.dto.PaymentDTO;
import com.comp5348.group06.onlinestore.dto.WarehouseDTO;
import com.comp5348.group06.onlinestore.dto.WarehouseItemDTO;
import com.comp5348.group06.onlinestore.errors.CustomerNotFoundException;
import com.comp5348.group06.onlinestore.errors.WarehouseItemNotFoundException;
import com.comp5348.group06.onlinestore.errors.WarehouseNotFoundException;
import com.comp5348.group06.onlinestore.model.*;
import com.comp5348.group06.onlinestore.repository.OrderRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseItemRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseRepository;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import com.comp5348.group06.onlinestore.status.WarehouseEnum;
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
    public WarehouseService(WarehouseRepository warehouseRepository, WarehouseItemRepository warehouseItemRepository, OrderRepository orderRepository, WarehouseItemService warehouseItemService) {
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

    @Transactional
    public WarehouseDTO updateWarehouseStatus(long warehouseId, WarehouseEnum.WarehouseStatus warehouseStatus){
        Warehouse warehouse = warehouseRepository.getReferenceById(warehouseId);
        warehouse.setWarehouseStatus(warehouseStatus);
        return new WarehouseDTO(warehouseRepository.save(warehouse));
    }

}
