package com.solidvessel.inventory.warehouse.service;

import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.inventory.warehouse.port.WarehousePort;
import com.solidvessel.inventory.warehouse.service.command.AddWarehouseCommand;
import com.solidvessel.shared.test.BaseUnitTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class AddWarehouseCommandServiceTest extends BaseUnitTest {

    @Mock
    private WarehousePort warehousePort;

    @Test
    void addWarehouse() {
        var commandService = new AddWarehouseCommandService(warehousePort);
        var savedWarehouse = Warehouse.builder().id(1L).name("Main").country("Turkey").city("Istanbul").zipCode("34000").build();
        when(warehousePort.save(new Warehouse("Main", "Turkey", "Istanbul", "34000"))).thenReturn(savedWarehouse);
        assertEquals(savedWarehouse, commandService.execute(new AddWarehouseCommand("Main", "Turkey", "Istanbul", "34000")));
    }
}
