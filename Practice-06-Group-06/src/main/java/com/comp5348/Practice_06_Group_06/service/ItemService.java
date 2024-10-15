package com.comp5348.Practice_06_Group_06.service;

import com.comp5348.Practice_06_Group_06.dto.ItemDTO;
import com.comp5348.Practice_06_Group_06.model.Item;
import com.comp5348.Practice_06_Group_06.model.Store;
import com.comp5348.Practice_06_Group_06.model.WarehouseItem;
import com.comp5348.Practice_06_Group_06.repository.ItemRepository;
import com.comp5348.Practice_06_Group_06.repository.StoreRepository;
import com.comp5348.Practice_06_Group_06.repository.WarehouseItemRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ItemService {
    private final ItemRepository itemRepository;
    private final StoreRepository storeRepository;
    private final WarehouseItemRepository warehouseItemRepository;

    @Autowired
    public ItemService(ItemRepository itemRepository, StoreRepository storeRepository, WarehouseItemRepository warehouseItemRepository){
        this.itemRepository = itemRepository;
        this.storeRepository = storeRepository;
        this.warehouseItemRepository = warehouseItemRepository;
    }

    @Transactional
    public ItemDTO createItem(Long storeId, String itemName, Double itemPrice, Integer itemAmount){
        Store store = storeRepository.getReferenceById(storeId);
        Item item = new Item(store, itemName, itemPrice, itemAmount);
        item = itemRepository.save(item);
        return new ItemDTO(item);
    }

    @Transactional
    public ItemDTO updateItemAmount(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        int itemTotalAmount = warehouseItemRepository.findByItem(item).stream()
                .mapToInt(WarehouseItem::getAmount)
                .sum();

        item.setItemTotalAmount(itemTotalAmount);
        itemRepository.save(item);
        return new ItemDTO(item);
    }
}
