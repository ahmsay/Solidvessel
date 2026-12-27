package com.solidvessel.inventory.stock.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProductStocksTest {

    @Test
    void totalQuantity() {
        assertEquals(7, new ProductStocks(List.of(new Stock(1L, 1L, 3), new Stock(1L, 2L, 4))).totalQuantity());
        assertEquals(0, new ProductStocks(List.of()).totalQuantity());
    }

    @Test
    void takesFromSingleWarehouseWhenItCoversTheAmount() {
        var productStocks = new ProductStocks(List.of(new Stock(1L, 1L, 3), new Stock(1L, 2L, 5)));
        assertEquals(List.of(new Stock(1L, 2L, 1)), productStocks.decreaseQuantity(4));
        assertEquals(4, productStocks.totalQuantity());
    }

    @Test
    void splitsAcrossWarehousesWhenNoneCoversTheAmount() {
        var productStocks = new ProductStocks(List.of(new Stock(1L, 1L, 1), new Stock(1L, 2L, 3), new Stock(1L, 3L, 5)));
        assertEquals(List.of(new Stock(1L, 3L, 0), new Stock(1L, 2L, 1)), productStocks.decreaseQuantity(7));
        assertEquals(2, productStocks.totalQuantity());
    }
}
