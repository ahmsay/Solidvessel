package com.solidvessel.inventory.stock.port;

import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.shared.query.QueryOptions;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface StockQueryPort {

    List<Stock> getByProductIds(List<Long> productIds);

    List<Stock> getByWarehouseId(Long warehouseId, QueryOptions queryOptions);

    Optional<Stock> getByProductIdAndWarehouseId(Long productId, Long warehouseId);

    Integer getTotalQuantity(Long productId);

    Map<Long, Integer> getTotalQuantities(List<Long> productIds);

    boolean hasStock(Long warehouseId);
}
