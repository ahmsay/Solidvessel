package com.solidvessel.inventory.adapter.out.warehouse.db;

import com.solidvessel.inventory.adapter.out.warehouse.db.entity.WarehouseJpaEntity;
import com.solidvessel.inventory.integrationtest.BaseDatabaseTest;
import com.solidvessel.shared.query.QueryOptions;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WarehouseDBQueryAdapterTest extends BaseDatabaseTest {

    @Autowired
    private WarehouseDBQueryAdapter warehouseDBQueryAdapter;

    @Test
    void getWarehouses() {
        persistEntity(new WarehouseJpaEntity("Main", "Turkey", "Istanbul", "34000"));
        var warehouses = warehouseDBQueryAdapter.getWarehouses(new QueryOptions(0));
        assertEquals(1, warehouses.size());
        assertEquals("Main", warehouses.getFirst().getName());
    }

    @Test
    void getById() {
        var id = persistEntity(new WarehouseJpaEntity("Main", "Turkey", "Istanbul", "34000")).getId();
        var warehouse = warehouseDBQueryAdapter.getById(id);
        assertEquals(id, warehouse.getId());
        assertEquals("Main", warehouse.getName());
    }

    @Test
    void getByIdNotFound() {
        assertThrows(EntityNotFoundException.class, () -> warehouseDBQueryAdapter.getById(-1L));
    }
}
