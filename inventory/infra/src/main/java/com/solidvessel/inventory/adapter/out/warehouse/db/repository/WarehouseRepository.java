package com.solidvessel.inventory.adapter.out.warehouse.db.repository;

import com.solidvessel.inventory.adapter.out.warehouse.db.entity.WarehouseJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<WarehouseJpaEntity, Long> {
}
