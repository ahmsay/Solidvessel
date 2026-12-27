package com.solidvessel.inventory.warehouse.service;

import com.solidvessel.inventory.common.exception.InventoryDomainException;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.inventory.warehouse.port.WarehousePort;
import com.solidvessel.inventory.warehouse.service.command.DeleteWarehouseCommand;
import com.solidvessel.shared.service.CommandService;
import com.solidvessel.shared.service.DomainComponent;
import com.solidvessel.shared.service.OperationResult;
import com.solidvessel.shared.service.ResultType;
import lombok.RequiredArgsConstructor;

@DomainComponent
@RequiredArgsConstructor
public class DeleteWarehouseCommandService implements CommandService<DeleteWarehouseCommand, OperationResult> {

    private final WarehousePort warehousePort;
    private final StockQueryPort stockQueryPort;

    @Override
    public OperationResult execute(DeleteWarehouseCommand command) {
        if (stockQueryPort.hasStock(command.id())) {
            throw new InventoryDomainException("Warehouse still has products in stock.");
        }
        warehousePort.delete(command.id());
        return new OperationResult("Warehouse is deleted successfully.", ResultType.SUCCESS);
    }
}
