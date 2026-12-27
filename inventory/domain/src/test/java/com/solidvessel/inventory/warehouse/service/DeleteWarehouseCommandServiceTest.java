package com.solidvessel.inventory.warehouse.service;

import com.solidvessel.inventory.common.exception.InventoryDomainException;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.inventory.warehouse.port.WarehousePort;
import com.solidvessel.inventory.warehouse.service.command.DeleteWarehouseCommand;
import com.solidvessel.shared.service.ResultType;
import com.solidvessel.shared.test.BaseUnitTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class DeleteWarehouseCommandServiceTest extends BaseUnitTest {

    @Mock
    private WarehousePort warehousePort;

    @Mock
    private StockQueryPort stockQueryPort;

    @Test
    void deleteWarehouse() {
        var commandService = new DeleteWarehouseCommandService(warehousePort, stockQueryPort);
        var operationResult = commandService.execute(new DeleteWarehouseCommand(1L));
        verify(warehousePort).delete(1L);
        assertEquals(ResultType.SUCCESS, operationResult.resultType());
    }

    @Test
    void rejectsDeletingWarehouseWithStock() {
        var commandService = new DeleteWarehouseCommandService(warehousePort, stockQueryPort);
        when(stockQueryPort.hasStock(1L)).thenReturn(true);
        assertThrows(InventoryDomainException.class, () -> commandService.execute(new DeleteWarehouseCommand(1L)));
        verifyNoInteractions(warehousePort);
    }
}
