package com.comp5348.Practice_06_Group_06.service;

import com.comp5348.Practice_06_Group_06.dto.DeliveryDTO;
import com.comp5348.Practice_06_Group_06.dto.StoreDTO;
import com.comp5348.Practice_06_Group_06.dto.WarehouseDTO;
import com.comp5348.Practice_06_Group_06.model.*;
import com.comp5348.Practice_06_Group_06.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StoreService {
    private final StoreRepository storeRepository;
    private final OrderRepository orderRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseItemRepository warehouseItemRepository;
    private final ItemRepository itemRepository;

    @Autowired
    public StoreService (StoreRepository storeRepository, OrderRepository orderRepository, WarehouseRepository warehouseRepository, WarehouseItemRepository warehouseItemRepository, ItemRepository itemRepository){
        this.storeRepository = storeRepository;
        this.orderRepository = orderRepository;
        this.warehouseRepository = warehouseRepository;
        this.warehouseItemRepository = warehouseItemRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public StoreDTO createStore(String storeName){
        Store store = new Store(storeName);
        store = storeRepository.save(store);
        return new StoreDTO(store);
    }

    @Transactional
    public StoreDTO getStore(){
        Store store = storeRepository.getReferenceById(getStore().getId());
        return new StoreDTO(store);
    }

}
