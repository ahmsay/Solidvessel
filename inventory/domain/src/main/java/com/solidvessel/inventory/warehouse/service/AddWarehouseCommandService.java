package com.solidvessel.inventory.warehouse.service;

import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.inventory.warehouse.port.WarehousePort;
import com.solidvessel.inventory.warehouse.service.command.AddWarehouseCommand;
import com.solidvessel.shared.service.CommandService;
import com.solidvessel.shared.service.DomainComponent;
import lombok.RequiredArgsConstructor;

@DomainComponent
@RequiredArgsConstructor
public class AddWarehouseCommandService implements CommandService<AddWarehouseCommand, Warehouse> {

    private final WarehousePort warehousePort;

    @Override
    public Warehouse execute(AddWarehouseCommand command) {
        return warehousePort.save(command.toDomainModel());
    }
}
