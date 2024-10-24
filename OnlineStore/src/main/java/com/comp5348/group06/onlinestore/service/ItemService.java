package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.ItemDTO;
import com.comp5348.group06.onlinestore.errors.ItemNotFoundException;
import com.comp5348.group06.onlinestore.model.Item;
import com.comp5348.group06.onlinestore.repository.ItemRepository;
import com.comp5348.group06.onlinestore.repository.WarehouseItemRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ItemService {
    private final ItemRepository itemRepository;
    private final WarehouseItemRepository warehouseItemRepository;

    @Autowired
    public ItemService(ItemRepository itemRepository, WarehouseItemRepository warehouseItemRepository){
        this.itemRepository = itemRepository;
        this.warehouseItemRepository = warehouseItemRepository;
    }

    @Transactional
    public ItemDTO createItem(String name, String category, Double price, String description, String imageUrl){
        Item item = new Item(name, category, price, description, imageUrl);
        item = itemRepository.save(item);
        return new ItemDTO(item);
    }

    @Transactional
    public List<ItemDTO> findAllItems() {
        List<Item> items = itemRepository.findAll();
        ArrayList<ItemDTO> itemDTOS = new ArrayList<>();
        for (Item item : items) {
            itemDTOS.add(new ItemDTO(item));
        }
        return itemDTOS;
    }

    @Transactional
    public ItemDTO findItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException(id));
        return new ItemDTO(item);
    }

    @Transactional
    public List<ItemDTO> searchItems(String keyword) {
        List<Item> items = new ArrayList<>();

        List<Item> itemsByName = itemRepository.findAllByNameContainingIgnoreCase(keyword);
        items.addAll(itemsByName);

        List<Item> itemsByCategory = itemRepository.findAllByCategoryContainingIgnoreCase(keyword);
        items.addAll(itemsByCategory);

        List<Item> itemsByDescription = itemRepository.findAllByDescriptionContainingIgnoreCase(keyword);
        items.addAll(itemsByDescription);

        Set<Long> itemIds = new HashSet<>();
        ArrayList<ItemDTO> itemDTOS = new ArrayList<>();
        for (Item item : items) {
            if (itemIds.add(item.getItemId())) {
                itemDTOS.add(new ItemDTO(item));
            }
        }
        return itemDTOS;
    }

    @Transactional
    public ItemDTO updateItemDetails(ItemDTO itemDTO) {
        Item item = itemRepository.findById(itemDTO.getItemId())
                .orElseThrow(() -> new ItemNotFoundException(itemDTO.getItemId()));
        item.setName(itemDTO.getName());
        item.setCategory(itemDTO.getCategory());
        item.setPrice(itemDTO.getPrice());
        item.setDescription(itemDTO.getDescription());
        item.setImageUrl(itemDTO.getImageUrl());
        return new ItemDTO(itemRepository.save(item));
    }

    @Transactional
    // very not sure about this function
    public int getStockForItem(Long itemId) {
        return itemRepository.getTotalStockByItemId(itemId);
    }

    @Transactional
    public ItemDTO updateItemAmount(ItemDTO itemDTO) {
        Item item = itemRepository.findById(itemDTO.getItemId())
                .orElseThrow(() -> new ItemNotFoundException(itemDTO.getItemId()));
        int totalAmount = getStockForItem(itemDTO.getItemId());
        item.setTotalStock(totalAmount);
        itemRepository.save(item);
        return new ItemDTO(item);
    }

    @Transactional
    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }

}
