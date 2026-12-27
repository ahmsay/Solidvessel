package com.solidvessel.inventory.stock.service;

import com.solidvessel.inventory.product.port.ProductQueryPort;
import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.inventory.stock.port.StockPort;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.inventory.stock.service.command.SetStockCommand;
import com.solidvessel.inventory.warehouse.port.WarehouseQueryPort;
import com.solidvessel.shared.test.BaseUnitTest;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class SetStockCommandServiceTest extends BaseUnitTest {

    @Mock
    private ProductQueryPort productQueryPort;

    @Mock
    private WarehouseQueryPort warehouseQueryPort;

    @Mock
    private StockQueryPort stockQueryPort;

    @Mock
    private StockPort stockPort;

    @InjectMocks
    private SetStockCommandService commandService;

    @Test
    void createsStock() {
        var savedStock = Stock.builder().id(5L).productId(1L).warehouseId(2L).quantity(8).build();
        when(stockQueryPort.getByProductIdAndWarehouseId(1L, 2L)).thenReturn(Optional.empty());
        when(stockPort.save(new Stock(1L, 2L, 8))).thenReturn(savedStock);
        assertEquals(savedStock, commandService.execute(new SetStockCommand(1L, 2L, 8)));
    }

    @Test
    void updatesExistingStock() {
        var updatedStock = Stock.builder().id(5L).productId(1L).warehouseId(2L).quantity(8).build();
        when(stockQueryPort.getByProductIdAndWarehouseId(1L, 2L))
                .thenReturn(Optional.of(Stock.builder().id(5L).productId(1L).warehouseId(2L).quantity(3).build()));
        when(stockPort.save(updatedStock)).thenReturn(updatedStock);
        assertEquals(updatedStock, commandService.execute(new SetStockCommand(1L, 2L, 8)));
    }

    @Test
    void rejectsUnknownProduct() {
        when(productQueryPort.getById(1L)).thenThrow(new IllegalArgumentException());
        assertThrows(IllegalArgumentException.class, () -> commandService.execute(new SetStockCommand(1L, 2L, 8)));
        verifyNoInteractions(stockPort);
    }

    @Test
    void rejectsUnknownWarehouse() {
        when(warehouseQueryPort.getById(2L)).thenThrow(new IllegalArgumentException());
        assertThrows(IllegalArgumentException.class, () -> commandService.execute(new SetStockCommand(1L, 2L, 8)));
        verifyNoInteractions(stockPort);
    }
}
