package com.solidvessel.inventory.adapter.in.product.rest;

import com.solidvessel.inventory.adapter.in.product.rest.mapper.ProductWebMapper;
import com.solidvessel.inventory.adapter.in.product.rest.request.AddProductRequest;
import com.solidvessel.inventory.adapter.in.product.rest.request.AddProductToCartRequest;
import com.solidvessel.inventory.adapter.in.product.rest.request.ChangeProductAvailabilityRequest;
import com.solidvessel.inventory.adapter.in.product.rest.request.UpdateProductRequest;
import com.solidvessel.inventory.adapter.in.product.rest.response.ProductAvailabilityResponse;
import com.solidvessel.inventory.adapter.in.product.rest.response.ProductResponse;
import com.solidvessel.inventory.adapter.in.product.rest.response.ProductSummaryResponse;
import com.solidvessel.inventory.product.model.Product;
import com.solidvessel.inventory.product.port.ProductQueryPort;
import com.solidvessel.inventory.product.service.*;
import com.solidvessel.inventory.product.service.command.DeleteProductCommand;
import com.solidvessel.inventory.product.service.command.DeleteProductsCommand;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.shared.query.QueryOptions;
import com.solidvessel.shared.service.OperationResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/product")
public class ProductController {

    private final ProductQueryPort productQueryPort;
    private final StockQueryPort stockQueryPort;
    private final AddProductCommandService addProductCommandService;
    private final AddProductToCartCommandService addProductToCartCommandService;
    private final DeleteProductCommandService deleteProductCommandService;
    private final DeleteProductsCommandService deleteProductsCommandService;
    private final UpdateProductCommandService updateProductCommandService;
    private final ChangeProductAvailabilityCommandService changeProductAvailabilityCommandService;
    private final ProductWebMapper productWebMapper;

    @PreAuthorize("hasAuthority('CUSTOMER')")
    @GetMapping
    public List<ProductSummaryResponse> getProducts(@RequestParam Integer pageNumber, @RequestParam(required = false) Integer pageSize) {
        return toSummaryResponses(productQueryPort.getProducts(QueryOptions.of(pageNumber, pageSize)));
    }

    @PreAuthorize("hasAuthority('CUSTOMER')")
    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return toResponse(productQueryPort.getById(id));
    }

    @PreAuthorize("hasAuthority('CUSTOMER')")
    @GetMapping("/ids")
    public List<ProductSummaryResponse> getByIds(@RequestParam List<Long> ids) {
        return toSummaryResponses(productQueryPort.getByIds(ids));
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @PostMapping
    public ProductResponse add(@RequestBody @Valid AddProductRequest request) {
        return toResponse(addProductCommandService.execute(request.toCommand()));
    }

    @PreAuthorize("hasAuthority('CUSTOMER')")
    @GetMapping("/{id}/isAvailable")
    public ProductAvailabilityResponse isAvailable(@PathVariable Long id, @RequestParam Integer quantity) {
        return productWebMapper.toResponse(productQueryPort.getById(id).isAvailable(quantity, stockQueryPort.getTotalQuantity(id)));
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @PostMapping("/changeAvailability")
    public ProductAvailabilityResponse changeAvailability(@RequestBody @Valid ChangeProductAvailabilityRequest request) {
        return productWebMapper.toResponse(changeProductAvailabilityCommandService.execute(request.toCommand()));
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @PutMapping
    public ProductResponse update(@RequestBody @Valid UpdateProductRequest request) {
        return toResponse(updateProductCommandService.execute(request.toCommand()));
    }

    @PreAuthorize("hasAuthority('CUSTOMER')")
    @PostMapping("/{id}/addToCart")
    public OperationResult addToCart(@PathVariable Long id, @RequestBody @Valid AddProductToCartRequest request) {
        return addProductToCartCommandService.execute(request.toCommand(id));
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @DeleteMapping("/{id}")
    public OperationResult deleteById(@PathVariable Long id) {
        return deleteProductCommandService.execute(new DeleteProductCommand(id));
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @DeleteMapping("/ids")
    public OperationResult deleteByIds(@RequestParam List<Long> ids) {
        return deleteProductsCommandService.execute(new DeleteProductsCommand(ids));
    }

    private ProductResponse toResponse(Product product) {
        return productWebMapper.toResponse(product, stockQueryPort.getTotalQuantity(product.getId()));
    }

    private List<ProductSummaryResponse> toSummaryResponses(List<Product> products) {
        var quantities = stockQueryPort.getTotalQuantities(products.stream().map(Product::getId).toList());
        return products.stream().map(product -> productWebMapper.toSummaryResponse(product, quantities.getOrDefault(product.getId(), 0))).toList();
    }
}
