package com.solidvessel.inventory.adapter.in.warehouse.rest;

import com.solidvessel.inventory.adapter.in.warehouse.rest.mapper.WarehouseWebMapper;
import com.solidvessel.inventory.adapter.in.warehouse.rest.request.AddWarehouseRequest;
import com.solidvessel.inventory.adapter.in.warehouse.rest.request.UpdateWarehouseRequest;
import com.solidvessel.inventory.warehouse.model.Warehouse;
import com.solidvessel.inventory.warehouse.port.WarehouseQueryPort;
import com.solidvessel.inventory.warehouse.service.AddWarehouseCommandService;
import com.solidvessel.inventory.warehouse.service.DeleteWarehouseCommandService;
import com.solidvessel.inventory.warehouse.service.UpdateWarehouseCommandService;
import com.solidvessel.inventory.warehouse.service.command.DeleteWarehouseCommand;
import com.solidvessel.shared.query.QueryOptions;
import com.solidvessel.shared.service.OperationResult;
import com.solidvessel.shared.test.controller.BaseControllerTest;
import com.solidvessel.shared.test.controller.WithMockCustomer;
import com.solidvessel.shared.test.controller.WithMockManager;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {WarehouseController.class})
public class WarehouseControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WarehouseQueryPort warehouseQueryPort;

    @MockitoBean
    private AddWarehouseCommandService addWarehouseCommandService;

    @MockitoBean
    private UpdateWarehouseCommandService updateWarehouseCommandService;

    @MockitoBean
    private DeleteWarehouseCommandService deleteWarehouseCommandService;

    @Autowired
    private WarehouseWebMapper warehouseWebMapper;

    @Test
    @WithMockManager
    void getWarehouses() throws Exception {
        var warehouse = Warehouse.builder().id(1L).name("Main").country("Turkey").city("Istanbul").zipCode("34000").build();
        when(warehouseQueryPort.getWarehouses(new QueryOptions(0))).thenReturn(List.of(warehouse));
        MvcResult mvcResult = mockMvc.perform(
                get("/warehouse")
                        .param("pageNumber", "0")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk()).andReturn();
        assertEquals(bodyOf(List.of(warehouseWebMapper.toResponse(warehouse))), bodyOf(mvcResult));
    }

    @Test
    @WithMockCustomer
    void getWarehousesAsCustomer() throws Exception {
        mockMvc.perform(
                get("/warehouse")
                        .param("pageNumber", "0")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isForbidden());
    }

    @Test
    @WithMockManager
    void getWarehouseById() throws Exception {
        var warehouse = Warehouse.builder().id(1L).name("Main").country("Turkey").city("Istanbul").zipCode("34000").build();
        when(warehouseQueryPort.getById(1L)).thenReturn(warehouse);
        MvcResult mvcResult = mockMvc.perform(
                get("/warehouse/1")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk()).andReturn();
        assertEquals(bodyOf(warehouseWebMapper.toResponse(warehouse)), bodyOf(mvcResult));
    }

    @Test
    @WithMockManager
    void getWarehouseByIdNotFound() throws Exception {
        when(warehouseQueryPort.getById(1L)).thenThrow(new EntityNotFoundException("Warehouse not found!"));
        mockMvc.perform(
                get("/warehouse/1")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isNotFound());
    }

    @Test
    @WithMockManager
    void addWarehouse() throws Exception {
        var request = new AddWarehouseRequest("Main", "Turkey", "Istanbul", "34000");
        var warehouse = Warehouse.builder().id(1L).name("Main").country("Turkey").city("Istanbul").zipCode("34000").build();
        when(addWarehouseCommandService.execute(request.toCommand())).thenReturn(warehouse);
        MvcResult mvcResult = mockMvc.perform(
                post("/warehouse")
                        .content(bodyOf(request))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk()).andReturn();
        assertEquals(bodyOf(warehouseWebMapper.toResponse(warehouse)), bodyOf(mvcResult));
    }

    @Test
    @WithMockManager
    void addWarehouseWithBlankName() throws Exception {
        var request = new AddWarehouseRequest(" ", "Turkey", "Istanbul", "34000");
        mockMvc.perform(
                post("/warehouse")
                        .content(bodyOf(request))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockCustomer
    void addWarehouseAsCustomer() throws Exception {
        var request = new AddWarehouseRequest("Main", "Turkey", "Istanbul", "34000");
        mockMvc.perform(
                post("/warehouse")
                        .content(bodyOf(request))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isForbidden());
    }

    @Test
    @WithMockManager
    void updateWarehouse() throws Exception {
        var request = new UpdateWarehouseRequest(1L, "Main", "Turkey", "Istanbul", "34000");
        var warehouse = Warehouse.builder().id(1L).name("Main").country("Turkey").city("Istanbul").zipCode("34000").build();
        when(updateWarehouseCommandService.execute(request.toCommand())).thenReturn(warehouse);
        MvcResult mvcResult = mockMvc.perform(
                put("/warehouse")
                        .content(bodyOf(request))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk()).andReturn();
        assertEquals(bodyOf(warehouseWebMapper.toResponse(warehouse)), bodyOf(mvcResult));
    }

    @Test
    @WithMockManager
    void updateWarehouseWithoutId() throws Exception {
        var request = new UpdateWarehouseRequest(null, "Main", "Turkey", "Istanbul", "34000");
        mockMvc.perform(
                put("/warehouse")
                        .content(bodyOf(request))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockManager
    void deleteWarehouse() throws Exception {
        when(deleteWarehouseCommandService.execute(new DeleteWarehouseCommand(1L))).thenReturn(OperationResult.defaultSuccessResult());
        MvcResult mvcResult = mockMvc.perform(
                delete("/warehouse/1")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk()).andReturn();
        assertEquals(bodyOf(OperationResult.defaultSuccessResult()), bodyOf(mvcResult));
    }
}
