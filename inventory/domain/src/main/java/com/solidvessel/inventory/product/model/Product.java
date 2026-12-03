package com.solidvessel.inventory.product.model;

import com.solidvessel.inventory.common.exception.InventoryDomainException;
import com.solidvessel.inventory.product.service.command.UpdateProductCommand;
import com.solidvessel.shared.model.DomainModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@AllArgsConstructor
@Getter
@SuperBuilder
public class Product extends DomainModel {

    private String name;
    private String description;
    private String brand;
    private String manufacturer;
    private Double price;
    private ProductCategory category;
    private ProductSubcategory subcategory;
    private Integer quantity;
    @Builder.Default
    private List<ProductAttribute> attributes = List.of();
    @Builder.Default
    private Boolean isAvailableInRegion = true;

    public static Product newProduct(String name, String description, String brand, String manufacturer, Double price,
                                     ProductCategory category, ProductSubcategory subcategory, Integer quantity,
                                     List<ProductAttribute> attributes) {
        validateSubcategory(category, subcategory);
        return new Product(name, description, brand, manufacturer, price, category, subcategory, quantity, attributes, true);
    }

    public void decreaseQuantity(Integer boughtQuantity) {
        quantity = quantity - boughtQuantity;
    }

    private ProductAvailability isAvailableInStock(Integer desiredQuantity) {
        if (desiredQuantity > quantity) {
            return ProductAvailability.notInStocks();
        }
        return ProductAvailability.available();
    }

    public ProductAvailability isAvailable(Integer desiredQuantity) {
        if (!isAvailableInRegion) {
            return ProductAvailability.notAvailableInRegion();
        }
        return isAvailableInStock(desiredQuantity);
    }

    public void update(UpdateProductCommand command) {
        validateSubcategory(command.category(), command.subcategory());
        this.name = command.name();
        this.description = command.description();
        this.brand = command.brand();
        this.manufacturer = command.manufacturer();
        this.price = command.price();
        this.category = command.category();
        this.subcategory = command.subcategory();
        this.quantity = command.quantity();
        this.attributes = command.attributes();
    }

    private static void validateSubcategory(ProductCategory category, ProductSubcategory subcategory) {
        if (subcategory != null && !subcategory.belongsTo(category)) {
            throw new InventoryDomainException("Subcategory does not belong to the selected category.");
        }
    }

    public void changeAvailability(Boolean isAvailable) {
        this.isAvailableInRegion = isAvailable;
    }
}
