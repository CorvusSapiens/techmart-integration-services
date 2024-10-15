package com.comp5348.Practice_06_Group_06.repository;

import com.comp5348.Practice_06_Group_06.model.Item;
import com.comp5348.Practice_06_Group_06.model.Warehouse;
import com.comp5348.Practice_06_Group_06.model.WarehouseItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WarehouseItemRepository extends JpaRepository<WarehouseItem, Long> {
    List<WarehouseItem> findByItem(Item item);
    WarehouseItem findByWarehouseAndItem(Warehouse warehouse, Item item);
}
