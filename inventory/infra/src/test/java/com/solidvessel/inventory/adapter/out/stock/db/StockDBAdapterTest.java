package com.solidvessel.inventory.adapter.out.stock.db;

import com.solidvessel.inventory.adapter.out.product.db.ProductDBAdapter;
import com.solidvessel.inventory.adapter.out.product.db.entity.ProductJpaEntity;
import com.solidvessel.inventory.adapter.out.stock.db.entity.StockJpaEntity;
import com.solidvessel.inventory.adapter.out.warehouse.db.WarehouseDBAdapter;
import com.solidvessel.inventory.adapter.out.warehouse.db.entity.WarehouseJpaEntity;
import com.solidvessel.inventory.integrationtest.BaseDatabaseTest;
import com.solidvessel.inventory.product.model.ProductCategory;
import com.solidvessel.inventory.product.model.ProductSubcategory;
import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.shared.query.QueryOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class StockDBAdapterTest extends BaseDatabaseTest {

    @Autowired
    private StockDBAdapter stockDBAdapter;

    @Autowired
    private StockDBQueryAdapter stockDBQueryAdapter;

    @Autowired
    private ProductDBAdapter productDBAdapter;

    @Autowired
    private WarehouseDBAdapter warehouseDBAdapter;

    @Autowired
    private TestEntityManager testEntityManager;

    private Long laptopId;
    private Long phoneId;
    private Long istanbulId;
    private Long hamburgId;

    @BeforeEach
    void persistProductsAndWarehouses() {
        laptopId = persistProduct("laptop");
        phoneId = persistProduct("phone");
        istanbulId = persistEntity(new WarehouseJpaEntity("Main", "Turkey", "Istanbul", "34000")).getId();
        hamburgId = persistEntity(new WarehouseJpaEntity("North", "Germany", "Hamburg", "20095")).getId();
    }

    @Test
    void saveAndUpdateStock() {
        var saved = stockDBAdapter.save(new Stock(laptopId, istanbulId, 5));
        flushAndClear();
        var stock = stockDBQueryAdapter.getByProductIdAndWarehouseId(laptopId, istanbulId).orElseThrow();
        assertEquals(saved.getId(), stock.getId());
        assertEquals(5, stock.getQuantity());
        stock.changeQuantity(2);
        stockDBAdapter.saveStocks(List.of(stock));
        flushAndClear();
        assertEquals(2, find(saved.getId(), StockJpaEntity.class).getQuantity());
        assertEquals(Optional.empty(), stockDBQueryAdapter.getByProductIdAndWarehouseId(laptopId, hamburgId));
    }

    @Test
    void rejectsSecondStockOfSameProductInSameWarehouse() {
        persistEntity(new StockJpaEntity(laptopId, istanbulId, 5));
        assertThrows(RuntimeException.class, () -> persistEntity(new StockJpaEntity(laptopId, istanbulId, 1)));
    }

    @Test
    void queryStocks() {
        persistStocks();
        assertEquals(List.of(istanbulId, hamburgId), stockDBQueryAdapter.getByProductIds(List.of(laptopId)).stream().map(Stock::getWarehouseId).toList());
        assertEquals(List.of(laptopId, phoneId), stockDBQueryAdapter.getByWarehouseId(istanbulId, new QueryOptions(0)).stream().map(Stock::getProductId).toList());
        assertEquals(List.of(phoneId), stockDBQueryAdapter.getByWarehouseId(istanbulId, new QueryOptions(1, 1)).stream().map(Stock::getProductId).toList());
    }

    @Test
    void getTotalQuantities() {
        persistStocks();
        assertEquals(Map.of(laptopId, 8, phoneId, 4), stockDBQueryAdapter.getTotalQuantities(List.of(laptopId, phoneId)));
        assertEquals(8, stockDBQueryAdapter.getTotalQuantity(laptopId));
        assertEquals(0, stockDBQueryAdapter.getTotalQuantity(-1L));
    }

    @Test
    void hasStock() {
        persistEntity(new StockJpaEntity(laptopId, istanbulId, 1));
        persistEntity(new StockJpaEntity(laptopId, hamburgId, 0));
        assertTrue(stockDBQueryAdapter.hasStock(istanbulId));
        assertFalse(stockDBQueryAdapter.hasStock(hamburgId));
    }

    @Test
    void stocksAreDeletedWithTheirProductOrWarehouse() {
        persistStocks();
        flushAndClear();
        productDBAdapter.delete(laptopId);
        flushAndClear();
        assertEquals(List.of(), stockDBQueryAdapter.getByProductIds(List.of(laptopId)));
        warehouseDBAdapter.delete(istanbulId);
        flushAndClear();
        assertEquals(List.of(), stockDBQueryAdapter.getByProductIds(List.of(phoneId)));
    }

    private void persistStocks() {
        persistEntity(new StockJpaEntity(laptopId, istanbulId, 5));
        persistEntity(new StockJpaEntity(laptopId, hamburgId, 3));
        persistEntity(new StockJpaEntity(phoneId, istanbulId, 4));
    }

    private Long persistProduct(String name) {
        return persistEntity(new ProductJpaEntity(name, "A device", "Samsung", "Samsung", 500D, ProductCategory.ELECTRONICS, ProductSubcategory.COMPUTERS, List.of(), true)).getId();
    }

    private void flushAndClear() {
        testEntityManager.flush();
        testEntityManager.clear();
    }
}
