package com.solidvessel.inventory.adapter.in.warehouse.rest;

import com.solidvessel.inventory.adapter.in.warehouse.rest.mapper.WarehouseWebMapper;
import com.solidvessel.inventory.adapter.in.warehouse.rest.request.AddWarehouseRequest;
import com.solidvessel.inventory.adapter.in.warehouse.rest.request.UpdateWarehouseRequest;
import com.solidvessel.inventory.adapter.in.warehouse.rest.response.WarehouseResponse;
import com.solidvessel.inventory.warehouse.port.WarehouseQueryPort;
import com.solidvessel.inventory.warehouse.service.AddWarehouseCommandService;
import com.solidvessel.inventory.warehouse.service.DeleteWarehouseCommandService;
import com.solidvessel.inventory.warehouse.service.UpdateWarehouseCommandService;
import com.solidvessel.inventory.warehouse.service.command.DeleteWarehouseCommand;
import com.solidvessel.shared.query.QueryOptions;
import com.solidvessel.shared.service.OperationResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/warehouse")
public class WarehouseController {

    private final WarehouseQueryPort warehouseQueryPort;
    private final AddWarehouseCommandService addWarehouseCommandService;
    private final UpdateWarehouseCommandService updateWarehouseCommandService;
    private final DeleteWarehouseCommandService deleteWarehouseCommandService;
    private final WarehouseWebMapper warehouseWebMapper;

    @PreAuthorize("hasAuthority('MANAGER')")
    @GetMapping
    public List<WarehouseResponse> getWarehouses(@RequestParam Integer pageNumber, @RequestParam(required = false) Integer pageSize) {
        return warehouseQueryPort.getWarehouses(QueryOptions.of(pageNumber, pageSize)).stream().map(warehouseWebMapper::toResponse).toList();
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @GetMapping("/{id}")
    public WarehouseResponse getById(@PathVariable Long id) {
        return warehouseWebMapper.toResponse(warehouseQueryPort.getById(id));
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @PostMapping
    public WarehouseResponse add(@RequestBody @Valid AddWarehouseRequest request) {
        return warehouseWebMapper.toResponse(addWarehouseCommandService.execute(request.toCommand()));
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @PutMapping
    public WarehouseResponse update(@RequestBody @Valid UpdateWarehouseRequest request) {
        return warehouseWebMapper.toResponse(updateWarehouseCommandService.execute(request.toCommand()));
    }

    @PreAuthorize("hasAuthority('MANAGER')")
    @DeleteMapping("/{id}")
    public OperationResult deleteById(@PathVariable Long id) {
        return deleteWarehouseCommandService.execute(new DeleteWarehouseCommand(id));
    }
}
