package com.solidvessel.inventory.adapter.in.stock.rest.response;

public record StockResponse(Long id, Long productId, Long warehouseId, Integer quantity) {
}
