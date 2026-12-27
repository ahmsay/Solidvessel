package com.solidvessel.inventory.product.service;

import com.solidvessel.inventory.common.exception.InventoryDomainException;
import com.solidvessel.inventory.product.event.ProductAvailableEvent;
import com.solidvessel.inventory.product.model.Product;
import com.solidvessel.inventory.product.model.ProductCategory;
import com.solidvessel.inventory.product.model.ProductSubcategory;
import com.solidvessel.inventory.product.port.ProductQueryPort;
import com.solidvessel.inventory.product.service.command.AddProductToCartCommand;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.shared.event.EventPublisher;
import com.solidvessel.shared.service.ResultType;
import com.solidvessel.shared.test.BaseUnitTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class AddProductToCartCommandServiceTest extends BaseUnitTest {

    @Mock
    private ProductQueryPort productQueryPort;

    @Mock
    private StockQueryPort stockQueryPort;

    @Mock
    private EventPublisher<ProductAvailableEvent> productAvailableEventEventPublisher;

    @Test
    void addProductToCart() {
        var command = new AddProductToCartCommand(1L, 4, "123");
        var commandService = new AddProductToCartCommandService(productQueryPort, stockQueryPort, productAvailableEventEventPublisher);
        var product = new Product("sickle", "A hand tool", "K2", "K2", 5D, ProductCategory.TOOL, ProductSubcategory.HAND_TOOLS, List.of(), true);
        when(productQueryPort.getById(1L)).thenReturn(product);
        when(stockQueryPort.getTotalQuantity(1L)).thenReturn(10);
        var operationResult = commandService.execute(command);
        verify(productAvailableEventEventPublisher).publish(new ProductAvailableEvent(product.getId(), product.getName(), product.getPrice(),
                product.getCategory(), product.getSubcategory(), command.quantity(), command.customerId()));
        assertEquals(ResultType.SUCCESS, operationResult.resultType());
    }

    @Test
    void productNotAvailable() {
        var command = new AddProductToCartCommand(1L, 4, "123");
        var commandService = new AddProductToCartCommandService(productQueryPort, stockQueryPort, productAvailableEventEventPublisher);
        var product = new Product("sickle", "A hand tool", "K2", "K2", 5D, ProductCategory.TOOL, ProductSubcategory.HAND_TOOLS, List.of(), true);
        when(productQueryPort.getById(1L)).thenReturn(product);
        when(stockQueryPort.getTotalQuantity(1L)).thenReturn(1);
        assertThrows(InventoryDomainException.class, () -> commandService.execute(command));
        verifyNoInteractions(productAvailableEventEventPublisher);
    }
}
