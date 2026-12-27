package com.solidvessel.inventory.stock.service.command;

import com.solidvessel.inventory.stock.model.Stock;

public record SetStockCommand(Long productId, Long warehouseId, Integer quantity) {

    public Stock toDomainModel() {
        return new Stock(productId, warehouseId, quantity);
    }
}
