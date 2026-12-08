package com.solidvessel.inventory.adapter.in.warehouse.rest.request;

import com.solidvessel.inventory.warehouse.service.command.UpdateWarehouseCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateWarehouseRequest(
        @NotNull Long id,
        @NotBlank String name,
        @NotBlank String country,
        @NotBlank String city,
        @NotBlank String zipCode
) {

    public UpdateWarehouseCommand toCommand() {
        return new UpdateWarehouseCommand(id, name, country, city, zipCode);
    }
}
