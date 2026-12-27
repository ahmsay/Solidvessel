package com.solidvessel.inventory.stock.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The stocks of a single product across all warehouses.
 */
public record ProductStocks(List<Stock> stocks) {

    public Integer totalQuantity() {
        return stocks.stream().mapToInt(Stock::getQuantity).sum();
    }

    /**
     * Takes the amount from the fullest warehouses first, so it is only split when no single warehouse can cover it.
     * Expects the total quantity to cover the amount. Returns only the stocks that are changed.
     */
    public List<Stock> decreaseQuantity(Integer amount) {
        var changedStocks = new ArrayList<Stock>();
        var remaining = amount;
        for (var stock : stocks.stream().sorted(Comparator.comparing(Stock::getQuantity).reversed()).toList()) {
            if (remaining == 0) {
                break;
            }
            var taken = Math.min(remaining, stock.getQuantity());
            stock.decreaseQuantity(taken);
            changedStocks.add(stock);
            remaining -= taken;
        }
        return changedStocks;
    }
}
