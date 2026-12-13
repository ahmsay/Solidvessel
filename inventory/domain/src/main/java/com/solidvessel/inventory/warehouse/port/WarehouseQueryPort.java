package com.solidvessel.inventory.warehouse.port;

import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.shared.query.QueryOptions;

import java.util.List;

public interface WarehouseQueryPort {

    List<Warehouse> getWarehouses(QueryOptions queryOptions);

    Warehouse getById(Long id);
}
