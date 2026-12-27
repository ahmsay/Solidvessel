package com.solidvessel.inventory.adapter.out.stock.db;

import com.solidvessel.inventory.adapter.out.stock.db.mapper.StockJpaMapper;
import com.solidvessel.inventory.adapter.out.stock.db.repository.ProductQuantity;
import com.solidvessel.inventory.adapter.out.stock.db.repository.StockRepository;
import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.shared.query.QueryOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.solidvessel.shared.jpa.query.PageUtil.withPage;

@Repository
@RequiredArgsConstructor
public class StockDBQueryAdapter implements StockQueryPort {

    private final StockRepository stockRepository;
    private final StockJpaMapper stockJpaMapper;

    @Override
    public List<Stock> getByProductIds(List<Long> productIds) {
        return stockRepository.findByProductIdInOrderById(productIds).stream().map(stockJpaMapper::toDomainModel).toList();
    }

    @Override
    public List<Stock> getByWarehouseId(Long warehouseId, QueryOptions queryOptions) {
        return stockRepository.findByWarehouseIdOrderById(warehouseId, withPage(queryOptions)).stream().map(stockJpaMapper::toDomainModel).toList();
    }

    @Override
    public Optional<Stock> getByProductIdAndWarehouseId(Long productId, Long warehouseId) {
        return stockRepository.findByProductIdAndWarehouseId(productId, warehouseId).map(stockJpaMapper::toDomainModel);
    }

    @Override
    public Integer getTotalQuantity(Long productId) {
        return getTotalQuantities(List.of(productId)).getOrDefault(productId, 0);
    }

    @Override
    public Map<Long, Integer> getTotalQuantities(List<Long> productIds) {
        return stockRepository.sumQuantitiesByProductIds(productIds).stream()
                .collect(Collectors.toMap(ProductQuantity::productId, productQuantity -> productQuantity.quantity().intValue()));
    }

    @Override
    public boolean hasStock(Long warehouseId) {
        return stockRepository.existsByWarehouseIdAndQuantityGreaterThan(warehouseId, 0);
    }
}
