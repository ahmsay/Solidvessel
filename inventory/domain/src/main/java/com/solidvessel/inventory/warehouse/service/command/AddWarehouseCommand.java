package com.solidvessel.inventory.warehouse.service.command;

import com.solidvessel.inventory.warehouse.model.Warehouse;

public record AddWarehouseCommand(String name, String country, String city, String zipCode) {

    public Warehouse toDomainModel() {
        return new Warehouse(name, country, city, zipCode);
    }
}
