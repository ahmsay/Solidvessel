package com.solidvessel.inventory.adapter.out.warehouse.db;

import com.solidvessel.inventory.adapter.out.warehouse.db.entity.WarehouseJpaEntity;
import com.solidvessel.inventory.adapter.out.warehouse.db.mapper.WarehouseJpaMapper;
import com.solidvessel.inventory.adapter.out.warehouse.db.repository.WarehouseRepository;
import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.inventory.warehouse.port.WarehousePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class WarehouseDBAdapter implements WarehousePort {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseJpaMapper warehouseJpaMapper;

    @Override
    public Warehouse save(Warehouse warehouse) {
        WarehouseJpaEntity warehouseJpaEntity = warehouseRepository.save(warehouseJpaMapper.toJpaEntity(warehouse));
        return warehouseJpaMapper.toDomainModel(warehouseJpaEntity);
    }

    @Override
    public void delete(Long id) {
        warehouseRepository.deleteById(id);
    }
}
