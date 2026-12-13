package com.solidvessel.inventory.warehouse.service;

import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.inventory.warehouse.port.WarehousePort;
import com.solidvessel.inventory.warehouse.port.WarehouseQueryPort;
import com.solidvessel.inventory.warehouse.service.command.UpdateWarehouseCommand;
import com.solidvessel.shared.service.CommandService;
import com.solidvessel.shared.service.DomainComponent;
import lombok.RequiredArgsConstructor;

@DomainComponent
@RequiredArgsConstructor
public class UpdateWarehouseCommandService implements CommandService<UpdateWarehouseCommand, Warehouse> {

    private final WarehouseQueryPort warehouseQueryPort;
    private final WarehousePort warehousePort;

    @Override
    public Warehouse execute(UpdateWarehouseCommand command) {
        var warehouse = warehouseQueryPort.getById(command.id());
        warehouse.update(command);
        return warehousePort.save(warehouse);
    }
}
