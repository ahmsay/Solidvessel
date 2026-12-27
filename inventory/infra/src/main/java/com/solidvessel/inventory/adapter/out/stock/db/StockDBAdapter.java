package com.solidvessel.inventory.adapter.out.stock.db;

import com.solidvessel.inventory.adapter.out.stock.db.mapper.StockJpaMapper;
import com.solidvessel.inventory.adapter.out.stock.db.repository.StockRepository;
import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.inventory.stock.port.StockPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class StockDBAdapter implements StockPort {

    private final StockRepository stockRepository;
    private final StockJpaMapper stockJpaMapper;

    @Override
    public Stock save(Stock stock) {
        return stockJpaMapper.toDomainModel(stockRepository.save(stockJpaMapper.toJpaEntity(stock)));
    }

    @Override
    public void saveStocks(List<Stock> stocks) {
        stockRepository.saveAll(stocks.stream().map(stockJpaMapper::toJpaEntity).toList());
    }
}
