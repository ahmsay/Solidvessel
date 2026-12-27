package com.solidvessel.inventory.adapter.in.stock.rest;

import com.solidvessel.inventory.adapter.in.stock.rest.mapper.StockWebMapper;
import com.solidvessel.inventory.adapter.in.stock.rest.request.SetStockRequest;
import com.solidvessel.inventory.stock.model.Stock;
import com.solidvessel.inventory.stock.port.StockQueryPort;
import com.solidvessel.inventory.stock.service.SetStockCommandService;
import com.solidvessel.shared.query.QueryOptions;
import com.solidvessel.shared.test.controller.BaseControllerTest;
import com.solidvessel.shared.test.controller.WithMockCustomer;
import com.solidvessel.shared.test.controller.WithMockManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {StockController.class})
public class StockControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StockQueryPort stockQueryPort;

    @MockitoBean
    private SetStockCommandService setStockCommandService;

    @Autowired
    private StockWebMapper stockWebMapper;

    private final Stock stock = Stock.builder().id(1L).productId(2L).warehouseId(3L).quantity(4).build();

    @Test
    @WithMockManager
    void getStocksOfProduct() throws Exception {
        when(stockQueryPort.getByProductIds(List.of(2L))).thenReturn(List.of(stock));
        var mvcResult = mockMvc.perform(get("/stock/ofProduct/2")).andExpect(status().isOk()).andReturn();
        assertEquals(bodyOf(List.of(stockWebMapper.toResponse(stock))), bodyOf(mvcResult));
    }

    @Test
    @WithMockManager
    void getStocksOfWarehouse() throws Exception {
        when(stockQueryPort.getByWarehouseId(3L, new QueryOptions(0))).thenReturn(List.of(stock));
        var mvcResult = mockMvc.perform(get("/stock/ofWarehouse/3").param("pageNumber", "0")).andExpect(status().isOk()).andReturn();
        assertEquals(bodyOf(List.of(stockWebMapper.toResponse(stock))), bodyOf(mvcResult));
    }

    @Test
    @WithMockManager
    void setStock() throws Exception {
        var request = new SetStockRequest(2L, 3L, 4);
        when(setStockCommandService.execute(request.toCommand())).thenReturn(stock);
        var mvcResult = mockMvc.perform(
                put("/stock")
                        .content(bodyOf(request))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk()).andReturn();
        assertEquals(bodyOf(stockWebMapper.toResponse(stock)), bodyOf(mvcResult));
    }

    @Test
    @WithMockManager
    void setNegativeStock() throws Exception {
        mockMvc.perform(
                put("/stock")
                        .content(bodyOf(new SetStockRequest(2L, 3L, -1)))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockCustomer
    void customersCannotAccessStocks() throws Exception {
        mockMvc.perform(get("/stock/ofProduct/2")).andExpect(status().isForbidden());
        mockMvc.perform(get("/stock/ofWarehouse/3").param("pageNumber", "0")).andExpect(status().isForbidden());
        mockMvc.perform(
                put("/stock")
                        .content(bodyOf(new SetStockRequest(2L, 3L, 4)))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isForbidden());
    }
}
