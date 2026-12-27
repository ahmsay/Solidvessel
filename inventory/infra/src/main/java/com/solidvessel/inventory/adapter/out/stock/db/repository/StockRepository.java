package com.solidvessel.inventory.adapter.out.stock.db.repository;

import com.solidvessel.inventory.adapter.out.stock.db.entity.StockJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<StockJpaEntity, Long> {

    List<StockJpaEntity> findByProductIdInOrderById(List<Long> productIds);

    List<StockJpaEntity> findByWarehouseIdOrderById(Long warehouseId, Pageable pageable);

    Optional<StockJpaEntity> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    boolean existsByWarehouseIdAndQuantityGreaterThan(Long warehouseId, Integer quantity);

    @Query("""
            select new com.solidvessel.inventory.adapter.out.stock.db.repository.ProductQuantity(s.productId, sum(s.quantity))
            from StockJpaEntity s where s.productId in :productIds group by s.productId
            """)
    List<ProductQuantity> sumQuantitiesByProductIds(List<Long> productIds);
}
