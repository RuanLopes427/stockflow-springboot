package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderCreateRequest;
import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderItemResponse;
import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderResponse;
import com.ruanlopes.stockflow.purchase.enums.PurchaseOrderStatus;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PurchaseOrderController.class)
@ActiveProfiles("test")
class PurchaseOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PurchaseOrderService purchaseOrderService;

    @Test
    public void shouldReturn201_whenOrderIsCreated() throws Exception {

        PurchaseOrderResponse response = new PurchaseOrderResponse(
                1L,
                PurchaseOrderStatus.DRAFT,
                1L,
                "Electronics",
                Instant.now(),
                null,
                null,
                List.of(),
                BigDecimal.valueOf(2000.00)
        );

        Mockito.when(purchaseOrderService
                        .create(Mockito.any(PurchaseOrderCreateRequest.class)))
                .thenReturn(response);


        mockMvc.perform(post("/api/purchase-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "supplierId": 1
                                    }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/purchase-orders/1"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void shouldReturn404_whenSupplierDoesNotExist() throws Exception{

        Mockito.when(purchaseOrderService.create(Mockito.any(PurchaseOrderCreateRequest.class)))
                .thenThrow(ResourceNotFoundException.class);

        mockMvc.perform(post("/api/purchase-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "supplierId": 1
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturn400_whenSupplierIdIsMissing() throws Exception {

        mockMvc.perform(post("/api/purchase-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    public void shouldReturn200_whenOrderExists() throws Exception{
        PurchaseOrderResponse response = new PurchaseOrderResponse(
                1L,
                PurchaseOrderStatus.DRAFT,
                1L,
                "Electronics",
                Instant.now(),
                null,
                null,
                List.of(  new PurchaseOrderItemResponse(
                        1L,
                        10L,
                        "SMART-001",
                        "Smartphone Samsung",
                        5,
                        BigDecimal.valueOf(1500.00),
                        BigDecimal.valueOf(7500.00)
                ),  new PurchaseOrderItemResponse(
                        2L,
                        2L,
                        "SMART-002",
                        "Smartphone Samsung A35",
                        4,
                        BigDecimal.valueOf(1500.00),
                        BigDecimal.valueOf(6000.00)
                )),
                BigDecimal.valueOf(13500.00)
        );

        Mockito.when(purchaseOrderService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/purchase-orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.items[0].subtotal").value(7500))
                .andExpect(jsonPath("$.items[1].subtotal").value(6000))
                .andExpect(jsonPath("$.total").value(13500));
    }

    @Test
    public void shouldReturn404_whenOrderDoesNotExist() throws Exception {

        Mockito.when(purchaseOrderService.findById(1L))
                .thenThrow(ResourceNotFoundException.class);

        mockMvc.perform(get("/api/purchase-orders/1"))
                .andExpect(status().isNotFound());
    }

}