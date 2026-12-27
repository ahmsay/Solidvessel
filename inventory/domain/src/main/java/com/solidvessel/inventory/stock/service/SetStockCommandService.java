package com.solidvessel.inventory.stock.service;

import com.solidvessel.inventory.product.port.ProductQueryPort;
import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.inventory.stock.port.StockPort;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.inventory.stock.service.command.SetStockCommand;
import com.solidvessel.inventory.warehouse.port.WarehouseQueryPort;
import com.solidvessel.shared.service.CommandService;
import com.solidvessel.shared.service.DomainComponent;
import lombok.RequiredArgsConstructor;

@DomainComponent
@RequiredArgsConstructor
public class SetStockCommandService implements CommandService<SetStockCommand, Stock> {

    private final ProductQueryPort productQueryPort;
    private final WarehouseQueryPort warehouseQueryPort;
    private final StockQueryPort stockQueryPort;
    private final StockPort stockPort;

    @Override
    public Stock execute(SetStockCommand command) {
        productQueryPort.getById(command.productId());
        warehouseQueryPort.getById(command.warehouseId());
        var stock = stockQueryPort.getByProductIdAndWarehouseId(command.productId(), command.warehouseId())
                .orElseGet(command::toDomainModel);
        stock.changeQuantity(command.quantity());
        return stockPort.save(stock);
    }
}
