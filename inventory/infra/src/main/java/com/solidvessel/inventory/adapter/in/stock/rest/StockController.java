package com.solidvessel.inventory.adapter.in.stock.rest;

import com.solidvessel.inventory.adapter.in.stock.rest.mapper.StockWebMapper;
import com.solidvessel.inventory.adapter.in.stock.rest.request.SetStockRequest;
import com.solidvessel.inventory.adapter.in.stock.rest.response.StockResponse;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.inventory.stock.service.SetStockCommandService;
import com.solidvessel.shared.query.QueryOptions;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stock")
public class StockController {

    private final StockQueryPort stockQueryPort;
    private final SetStockCommandService setStockCommandService;
    private final StockWebMapper stockWebMapper;

    @PreAuthorize("hasAuthority('MANAGER')")
    @GetMapping("/ofProduct/{productId}")
    public List<StockResponse> getStocksOfProduct(@PathVariable Long productId) {
        return stockQueryPort.getByProductIds(List.of(productId)).stream().map(stockWebMapper::toResponse).toList();
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @GetMapping("/ofWarehouse/{warehouseId}")
    public List<StockResponse> getStocksOfWarehouse(@PathVariable Long warehouseId, @RequestParam Integer pageNumber, @RequestParam(required = false) Integer pageSize) {
        return stockQueryPort.getByWarehouseId(warehouseId, QueryOptions.of(pageNumber, pageSize)).stream().map(stockWebMapper::toResponse).toList();
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @PutMapping
    public StockResponse set(@RequestBody @Valid SetStockRequest request) {
        return stockWebMapper.toResponse(setStockCommandService.execute(request.toCommand()));
    }
}
