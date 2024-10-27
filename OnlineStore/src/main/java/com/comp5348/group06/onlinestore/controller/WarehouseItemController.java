package com.comp5348.group06.onlinestore.controller;

import com.comp5348.group06.onlinestore.service.WarehouseItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/warehouseItems")
public class WarehouseItemController {
    private final WarehouseItemService warehouseItemService;

    @Autowired
    public WarehouseItemController(WarehouseItemService warehouseItemService) {
        this.warehouseItemService = warehouseItemService;
    }

}
