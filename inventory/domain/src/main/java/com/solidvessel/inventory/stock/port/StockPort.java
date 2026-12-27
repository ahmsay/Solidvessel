package com.solidvessel.inventory.stock.port;

import com.solidvessel.inventory.stock.model.Stock;

import java.util.List;

public interface StockPort {

    Stock save(Stock stock);

    void saveStocks(List<Stock> stocks);
}
