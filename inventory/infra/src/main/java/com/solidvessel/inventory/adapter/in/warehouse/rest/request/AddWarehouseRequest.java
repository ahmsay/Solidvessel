package com.solidvessel.inventory.adapter.in.warehouse.rest.request;

import com.solidvessel.inventory.warehouse.service.command.AddWarehouseCommand;
import jakarta.validation.constraints.NotBlank;

public record AddWarehouseRequest(
        @NotBlank String name,
        @NotBlank String country,
        @NotBlank String city,
        @NotBlank String zipCode
) {

    public AddWarehouseCommand toCommand() {
        return new AddWarehouseCommand(name, country, city, zipCode);
    }
}
