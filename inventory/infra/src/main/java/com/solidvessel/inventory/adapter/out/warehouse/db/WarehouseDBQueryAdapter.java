package com.solidvessel.inventory.adapter.out.warehouse.db;

import com.solidvessel.inventory.adapter.out.warehouse.db.mapper.WarehouseJpaMapper;
import com.solidvessel.inventory.adapter.out.warehouse.db.repository.WarehouseRepository;
import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.inventory.warehouse.port.WarehouseQueryPort;
import com.solidvessel.shared.query.QueryOptions;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.solidvessel.shared.jpa.query.PageUtil.withPage;

@Repository
@RequiredArgsConstructor
public class WarehouseDBQueryAdapter implements WarehouseQueryPort {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseJpaMapper warehouseJpaMapper;

    @Override
    public List<Warehouse> getWarehouses(QueryOptions queryOptions) {
        return warehouseRepository.findAll(withPage(queryOptions)).stream().map(warehouseJpaMapper::toDomainModel).toList();
    }

    @Override
    public Warehouse getById(Long id) {
        return warehouseRepository.findById(id).map(warehouseJpaMapper::toDomainModel).orElseThrow(() -> new EntityNotFoundException("Warehouse not found!"));
    }
}
