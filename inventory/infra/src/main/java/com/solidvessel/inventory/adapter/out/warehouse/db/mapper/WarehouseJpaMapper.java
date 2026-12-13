package com.solidvessel.inventory.adapter.out.warehouse.db.mapper;

import com.solidvessel.inventory.adapter.out.warehouse.db.entity.WarehouseJpaEntity;
import com.solidvessel.inventory.warehouse.model.Warehouse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WarehouseJpaMapper {

    WarehouseJpaEntity toJpaEntity(Warehouse warehouse);

    Warehouse toDomainModel(WarehouseJpaEntity warehouse);
}
