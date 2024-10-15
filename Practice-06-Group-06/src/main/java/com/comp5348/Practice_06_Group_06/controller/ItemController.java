package com.comp5348.Practice_06_Group_06.controller;

import com.comp5348.Practice_06_Group_06.dto.ItemDTO;
import com.comp5348.Practice_06_Group_06.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/items")
public class ItemController {
    private final ItemService itemService;

    @Autowired
    public ItemController(ItemService itemService){
        this.itemService = itemService;
    }

    @PutMapping("/{itemId}/update-amount")
    public ResponseEntity<ItemDTO> updateItem(@PathVariable Long itemId){
        ItemDTO item = itemService.updateItemAmount(itemId);
        return ResponseEntity.ok(item);
    }
}
