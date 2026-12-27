package com.solidvessel.inventory.adapter.in.stock.rest.request;

import com.solidvessel.inventory.stock.service.command.SetStockCommand;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SetStockRequest(@NotNull Long productId, @NotNull Long warehouseId, @NotNull @Min(0) Integer quantity) {

    public SetStockCommand toCommand() {
        return new SetStockCommand(productId, warehouseId, quantity);
    }
}
