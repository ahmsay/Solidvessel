package com.solidvessel.inventory.product.service;

import com.solidvessel.inventory.common.exception.InventoryDomainException;
import com.solidvessel.inventory.payment.event.PaymentSavedEvent;
import com.solidvessel.inventory.product.event.ProductsCheckedEvent;
import com.solidvessel.inventory.product.model.Product;
import com.solidvessel.inventory.product.model.ProductCategory;
import com.solidvessel.inventory.product.port.ProductQueryPort;
import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.inventory.stock.port.StockPort;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.shared.event.EventPublisher;
import com.solidvessel.shared.test.BaseUnitTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class UpdateProductQuantitiesCommandServiceTest extends BaseUnitTest {

    @Mock
    private ProductQueryPort productQueryPort;

    @Mock
    private StockPort stockPort;

    @Mock
    private StockQueryPort stockQueryPort;

    @Mock
    private EventPublisher<ProductsCheckedEvent> productsCheckedEventPublisher;

    @Test
    void updateProductQuantities() {
        mockProducts();
        when(stockQueryPort.getByProductIds(List.of(1L, 3L))).thenReturn(List.of(new Stock(1L, 1L, 6), new Stock(3L, 1L, 1), new Stock(3L, 2L, 3)));
        createCommandService().execute(createEvent(5, 4));
        verify(stockPort).saveStocks(List.of(new Stock(1L, 1L, 1), new Stock(3L, 2L, 0), new Stock(3L, 1L, 0)));
        verify(productsCheckedEventPublisher).publish(new ProductsCheckedEvent(1L, true, "123"));
    }

    @Test
    void savesNothingWhenOneOfTheProductsIsNotAvailable() {
        mockProducts();
        when(stockQueryPort.getByProductIds(List.of(1L, 3L))).thenReturn(List.of(new Stock(1L, 1L, 6), new Stock(3L, 1L, 1), new Stock(3L, 2L, 3)));
        var commandService = createCommandService();
        var event = createEvent(5, 5);
        assertThrows(InventoryDomainException.class, () -> commandService.execute(event));
        verify(productsCheckedEventPublisher).publish(new ProductsCheckedEvent(1L, false, "123"));
        verifyNoInteractions(stockPort);
    }

    @Test
    void productWithoutStockIsNotAvailable() {
        mockProducts();
        when(stockQueryPort.getByProductIds(List.of(1L, 3L))).thenReturn(List.of());
        var commandService = createCommandService();
        var event = createEvent(1, 1);
        assertThrows(InventoryDomainException.class, () -> commandService.execute(event));
        verify(productsCheckedEventPublisher).publish(new ProductsCheckedEvent(1L, false, "123"));
        verifyNoInteractions(stockPort);
    }

    private UpdateProductQuantitiesCommandService createCommandService() {
        return new UpdateProductQuantitiesCommandService(productQueryPort, stockPort, stockQueryPort, productsCheckedEventPublisher);
    }

    private PaymentSavedEvent createEvent(Integer firstQuantity, Integer secondQuantity) {
        var productQuantities = new HashMap<Long, Integer>();
        productQuantities.put(1L, firstQuantity);
        productQuantities.put(3L, secondQuantity);
        return new PaymentSavedEvent(1L, "123", productQuantities);
    }

    private void mockProducts() {
        when(productQueryPort.getByIds(List.of(1L, 3L))).thenReturn(List.of(
                Product.builder().id(1L).name("shirt").price(5D).category(ProductCategory.CLOTHING).build(),
                Product.builder().id(3L).name("pants").price(10D).category(ProductCategory.CLOTHING).build()
        ));
    }
}
