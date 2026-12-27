package com.solidvessel.inventory.product.service;

import com.solidvessel.inventory.common.exception.InventoryDomainException;
import com.solidvessel.inventory.payment.event.PaymentSavedEvent;
import com.solidvessel.inventory.product.event.ProductsCheckedEvent;
import com.solidvessel.inventory.product.model.Product;
import com.solidvessel.inventory.product.port.ProductQueryPort;
import com.solidvessel.inventory.stock.model.ProductStocks;
import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.inventory.stock.port.StockPort;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.shared.event.EventPublisher;
import com.solidvessel.shared.service.DomainComponent;
import com.solidvessel.shared.service.VoidCommandService;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@DomainComponent
@RequiredArgsConstructor
public class UpdateProductQuantitiesCommandService implements VoidCommandService<PaymentSavedEvent> {

    private final ProductQueryPort productQueryPort;
    private final StockPort stockPort;
    private final StockQueryPort stockQueryPort;
    private final EventPublisher<ProductsCheckedEvent> productsCheckedEventPublisher;

    @Override
    public void execute(PaymentSavedEvent command) {
        var productQuantities = command.productQuantities();
        var productIds = productQuantities.keySet().stream().toList();
        List<Product> products = productQueryPort.getByIds(productIds);
        var stocksByProductId = stockQueryPort.getByProductIds(productIds).stream().collect(Collectors.groupingBy(Stock::getProductId));
        var changedStocks = new ArrayList<Stock>();
        products.forEach(product -> {
            var boughtQuantity = productQuantities.get(product.getId());
            var productStocks = new ProductStocks(stocksByProductId.getOrDefault(product.getId(), List.of()));
            var availability = product.isAvailable(boughtQuantity, productStocks.totalQuantity());
            if (availability.getIsAvailable()) {
                changedStocks.addAll(productStocks.decreaseQuantity(boughtQuantity));
            } else {
                productsCheckedEventPublisher.publish(new ProductsCheckedEvent(command.paymentId(), false, command.customerId()));
                throw new InventoryDomainException("Products are not available.");
            }
        });
        stockPort.saveStocks(changedStocks);
        productsCheckedEventPublisher.publish(new ProductsCheckedEvent(command.paymentId(), true, command.customerId()));
    }
}
