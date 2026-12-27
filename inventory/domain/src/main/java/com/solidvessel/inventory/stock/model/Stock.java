package com.solidvessel.inventory.stock.model;

import com.solidvessel.shared.model.DomainModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

@AllArgsConstructor
@Getter
@SuperBuilder
public class Stock extends DomainModel {

    private Long productId;
    private Long warehouseId;
    private Integer quantity;

    public void changeQuantity(Integer newQuantity) {
        quantity = newQuantity;
    }

    public void decreaseQuantity(Integer amount) {
        quantity = quantity - amount;
    }
}
