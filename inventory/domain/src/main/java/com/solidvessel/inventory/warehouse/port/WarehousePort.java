package com.solidvessel.inventory.warehouse.port;

import com.solidvessel.inventory.warehouse.model.Warehouse;

public interface WarehousePort {

    Warehouse save(Warehouse warehouse);

    void delete(Long id);
}
