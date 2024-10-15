package com.comp5348.Practice_06_Group_06.dto;

import com.comp5348.Practice_06_Group_06.model.Item;
import com.comp5348.Practice_06_Group_06.model.Warehouse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.Map;

@RequiredArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WarehouseDTO {
    private Long id;
    private Collection<ItemDTO> items;
    @Getter
    private Map<Warehouse, Integer> warehouseAllocation;

    public WarehouseDTO(Warehouse warehouseEntity){
        this.id = warehouseEntity.getWarehouseId();
        for(Item item: warehouseEntity.getItems()){
            this.items.add(new ItemDTO(item));
        }
    }

    public void setWarehouseAllocation(Map<Warehouse, Integer> warehouseAllocation) {
        this.warehouseAllocation = warehouseAllocation;
    }
}
