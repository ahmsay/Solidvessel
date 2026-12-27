package com.solidvessel.inventory.adapter.out.stock.db.mapper;

import com.solidvessel.inventory.adapter.out.stock.db.entity.StockJpaEntity;
import com.solidvessel.inventory.stock.model.Stock;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface StockJpaMapper {

    StockJpaEntity toJpaEntity(Stock stock);

    Stock toDomainModel(StockJpaEntity stock);
}
