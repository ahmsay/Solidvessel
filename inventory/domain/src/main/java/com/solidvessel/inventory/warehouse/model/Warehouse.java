package com.solidvessel.inventory.warehouse.model;

import com.solidvessel.inventory.warehouse.service.command.UpdateWarehouseCommand;
import com.solidvessel.shared.model.DomainModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

@AllArgsConstructor
@Getter
@SuperBuilder
public class Warehouse extends DomainModel {

    private String name;
    private String country;
    private String city;
    private String zipCode;

    public void update(UpdateWarehouseCommand command) {
        this.name = command.name();
        this.country = command.country();
        this.city = command.city();
        this.zipCode = command.zipCode();
    }
}
