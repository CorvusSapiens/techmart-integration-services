package com.comp5348.group06.onlinestore.client;

import com.comp5348.group06.onlinestore.dto.DeliveryDTO;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class WarehouseItemClientFallback implements WarehouseItemClient {
    private static final Logger logger = LoggerFactory.getLogger(WarehouseItemClientFallback.class);
    @Override
    public Boolean checkStock(Long itemId, Long orderId) {
        // 记录日志
        logger.warn("Fallback triggered: checkStock for itemId {} and orderId {} failed", itemId, orderId);
        // 返回默认响应
        return false;
    }

    @Override
    public List<DeliveryDTO> allocateWarehouse(Long orderId) {
        // 记录日志
        logger.warn("Fallback triggered: allocateWarehouse for orderId {} failed", orderId);
        return Collections.emptyList();
    }
}

