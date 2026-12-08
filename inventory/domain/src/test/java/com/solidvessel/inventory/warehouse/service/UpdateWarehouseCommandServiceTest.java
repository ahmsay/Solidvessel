package com.solidvessel.inventory.warehouse.service;

import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.inventory.warehouse.port.WarehousePort;
import com.solidvessel.inventory.warehouse.port.WarehouseQueryPort;
import com.solidvessel.inventory.warehouse.service.command.UpdateWarehouseCommand;
import com.solidvessel.shared.test.BaseUnitTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class UpdateWarehouseCommandServiceTest extends BaseUnitTest {

    @Mock
    private WarehouseQueryPort warehouseQueryPort;

    @Mock
    private WarehousePort warehousePort;

    @Test
    void updateWarehouse() {
        var commandService = new UpdateWarehouseCommandService(warehouseQueryPort, warehousePort);
        when(warehouseQueryPort.getById(1L)).thenReturn(Warehouse.builder().id(1L).name("Main").country("Turkey").city("Istanbul").zipCode("34000").build());
        var updatedWarehouse = Warehouse.builder().id(1L).name("North").country("Germany").city("Hamburg").zipCode("20095").build();
        when(warehousePort.save(updatedWarehouse)).thenReturn(updatedWarehouse);
        assertEquals(updatedWarehouse, commandService.execute(new UpdateWarehouseCommand(1L, "North", "Germany", "Hamburg", "20095")));
    }
}
