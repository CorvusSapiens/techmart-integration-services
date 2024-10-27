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
    public ResponseEntity<ItemDTO> createItem(@Valid @RequestBody CreateItemRequest request) {
        ItemDTO newItem = itemService.createItem(
                request.name,
                request.category,
                request.price,
                request.description,
                request.imageUrl
        );
        return ResponseEntity.status(201).body(newItem);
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
    public ResponseEntity<List<ItemDTO>> searchItems(@RequestBody SearchRequest request) {
        List<ItemDTO> items = itemService.searchItems(request.keyword);
        return ResponseEntity.ok(items);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemDTO> updateItemDetails(@PathVariable Long id, @Valid @RequestBody UpdateRequest request) {
        ItemDTO updatedItem = itemService.updateItemDetails(
                id,
                request.name,
                request.category,
                request.price,
                request.description,
                request.imageUrl
        );
        return ResponseEntity.ok(updatedItem);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

    public static class CreateItemRequest {
        public String name;
        public String category;
        public Double price;
        public String description;
        public String imageUrl;
    }

    public static class SearchRequest {
        public String keyword;
    }

    public static class UpdateRequest {
        public String name;
        public String category;
        public Double price;
        public String description;
        public String imageUrl;
    }
}
