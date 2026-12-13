package com.solidvessel.inventory.warehouse.model;

import com.solidvessel.inventory.warehouse.service.command.UpdateWarehouseCommand;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WarehouseTest {

    @Test
    void update() {
        var warehouse = Warehouse.builder().id(1L).name("Main").country("Turkey").city("Istanbul").zipCode("34000").build();
        warehouse.update(new UpdateWarehouseCommand(1L, "North", "Germany", "Hamburg", "20095"));
        assertEquals(Warehouse.builder().id(1L).name("North").country("Germany").city("Hamburg").zipCode("20095").build(), warehouse);
    }
}
