package com.solidvessel.inventory.adapter.in.stock.rest.mapper;

import com.solidvessel.inventory.adapter.in.stock.rest.response.StockResponse;
import com.solidvessel.inventory.stock.model.Stock;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface StockWebMapper {

    StockResponse toResponse(Stock stock);
}
