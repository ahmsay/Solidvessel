package com.solidvessel.inventory.product.port;

import com.solidvessel.inventory.product.model.Product;

import java.util.List;

public interface ProductPort {

    Product save(Product product);

    void delete(Long id);

    void deleteByIds(List<Long> ids);
}
