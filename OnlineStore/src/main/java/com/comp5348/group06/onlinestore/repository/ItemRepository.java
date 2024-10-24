package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findAllByNameContainingIgnoreCase(String name);
    List<Item> findAllByCategoryContainingIgnoreCase(String category);
    List<Item> findAllByDescriptionContainingIgnoreCase(String description);
    @Query("SELECT SUM(wi.stock) FROM WarehouseItem wi WHERE wi.item.itemId = :itemId")
    int getTotalStockByItemId(Long itemId);
}
