package com.solidvessel.inventory.adapter.out.warehouse.db;

import com.solidvessel.inventory.adapter.out.warehouse.db.entity.WarehouseJpaEntity;
import com.solidvessel.inventory.integrationtest.BaseDatabaseTest;
import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.inventory.warehouse.service.command.UpdateWarehouseCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class WarehouseDBAdapterTest extends BaseDatabaseTest {

    @Autowired
    private WarehouseDBAdapter warehouseDBAdapter;

    @Autowired
    private WarehouseDBQueryAdapter warehouseDBQueryAdapter;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void saveAndUpdateWarehouse() {
        var id = warehouseDBAdapter.save(new Warehouse("Main", "Turkey", "Istanbul", "34000")).getId();
        flushAndClear();
        var warehouse = warehouseDBQueryAdapter.getById(id);
        assertEquals("Main", warehouse.getName());
        assertEquals("Turkey", warehouse.getCountry());
        assertEquals("Istanbul", warehouse.getCity());
        assertEquals("34000", warehouse.getZipCode());

        warehouse.update(new UpdateWarehouseCommand(id, "North", "Germany", "Hamburg", "20095"));
        warehouseDBAdapter.save(warehouse);
        flushAndClear();
        var updatedWarehouse = warehouseDBQueryAdapter.getById(id);
        assertEquals("North", updatedWarehouse.getName());
        assertEquals("Germany", updatedWarehouse.getCountry());
        assertEquals("Hamburg", updatedWarehouse.getCity());
        assertEquals("20095", updatedWarehouse.getZipCode());
    }

    @Test
    void delete() {
        var id = persistEntity(new WarehouseJpaEntity("Main", "Turkey", "Istanbul", "34000")).getId();
        warehouseDBAdapter.delete(id);
        flushAndClear();
        assertNull(find(id, WarehouseJpaEntity.class));
    }

    private void flushAndClear() {
        testEntityManager.flush();
        testEntityManager.clear();
    }
}
