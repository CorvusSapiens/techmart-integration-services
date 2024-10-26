package com.comp5348.group06.onlinestore.controller;

import com.comp5348.group06.onlinestore.dto.ItemDTO;
import com.comp5348.group06.onlinestore.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final ItemService itemService;

    @Autowired
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    public ResponseEntity<ItemDTO> createItem(@Valid @RequestBody ItemDTO itemDTO) {
        ItemDTO createdItem = itemService.createItem(
                itemDTO.getName(),
                itemDTO.getCategory(),
                itemDTO.getPrice(),
                itemDTO.getDescription(),
                itemDTO.getImageUrl()
        );
        return ResponseEntity.status(201).body(createdItem);
    }

    @GetMapping
    public ResponseEntity<List<ItemDTO>> findAllItems() {
        List<ItemDTO> items = itemService.findAllItems();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemDTO> findItemById(@PathVariable Long id) {
        ItemDTO item = itemService.findItemById(id);
        return ResponseEntity.ok(item);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ItemDTO>> searchItems(@RequestParam String keyword) {
        List<ItemDTO> items = itemService.searchItems(keyword);
        return ResponseEntity.ok(items);
    }

    @PutMapping
    public ResponseEntity<ItemDTO> updateItemDetails(@Valid @RequestBody ItemDTO itemDTO) {
        ItemDTO updatedItem = itemService.updateItemDetails(itemDTO);
        return ResponseEntity.ok(updatedItem);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
