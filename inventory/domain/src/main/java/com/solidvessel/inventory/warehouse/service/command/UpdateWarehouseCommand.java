package com.solidvessel.inventory.warehouse.service.command;

public record UpdateWarehouseCommand(Long id, String name, String country, String city, String zipCode) {
}
