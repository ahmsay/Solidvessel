package com.solidvessel.inventory.adapter.in.warehouse.rest.mapper;

import com.solidvessel.inventory.adapter.in.warehouse.rest.response.WarehouseResponse;
import com.solidvessel.inventory.warehouse.model.Warehouse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WarehouseWebMapper {

    WarehouseResponse toResponse(Warehouse warehouse);
}
