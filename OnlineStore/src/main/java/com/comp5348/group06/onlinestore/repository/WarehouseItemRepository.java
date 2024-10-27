package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Item;
import com.comp5348.group06.onlinestore.model.Warehouse;
import com.comp5348.group06.onlinestore.model.WarehouseItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WarehouseItemRepository extends JpaRepository<WarehouseItem, Long> {
    List<WarehouseItem> findAllByItem(Item item);
    List<WarehouseItem> findAllByWarehouse(Warehouse warehouse);
    Optional<WarehouseItem> findByItemAndWarehouse(Item item, Warehouse warehouse);
}
