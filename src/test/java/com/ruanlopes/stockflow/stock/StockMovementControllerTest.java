package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.stock.dto.StockAdjustmentRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementResponse;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StockMovementController.class)
@ActiveProfiles("test")
class StockMovementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StockMovementService stockService;

    @Test
    public void shouldReturn201_whenMovementIsValid() throws Exception {

        StockMovementResponse response = new StockMovementResponse(
                1L,
                MovementType.OUT,
                MovementReason.SALE,
                2,
                BigDecimal.valueOf(199.990),
                10,
                BigDecimal.valueOf(199.990),
                Instant.now(),
                "I don't know",
                1L
        );

        Mockito.when(stockService.register(Mockito.any(StockMovementRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/stock/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "type": "OUT",
                                    "reason": "SALE",
                                    "quantity": 2,
                                    "note": "I don't know",
                                    "productId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    public void shouldReturn422_whenTypeNotAllowWithReason() throws Exception {

        Mockito.when(stockService
                        .register(Mockito.any(StockMovementRequest.class)))
                .thenThrow(new BusinessRuleException(ErrorCode.INVALID_MOVEMENT_REASON, "Reason is not compatible with the movement type"));

        mockMvc.perform(post("/api/stock/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                            {
                                            "type": "IN",
                                            "reason": "SALE",
                                            "quantity": 2,
                                            "note": "I don't know",
                                            "productId": 1
                                            }
                                """))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_MOVEMENT_REASON"));
    }

    @Test
    public void shouldReturn400_whenQuantityIsZero() throws Exception {

        mockMvc.perform(post("/api/stock/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                          {
                                          "type": "IN",
                                          "reason": "PURCHASE_RECEIPT",
                                          "quantity": 0,
                                          "note": "I don't know",
                                          "productId": 1
                                          }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("quantity"));
    }

    @Test
    public void shouldReturn404_whenProductNotFound() throws Exception {

        Mockito.when(stockService.register(Mockito.any(StockMovementRequest.class)))
                .thenThrow(new ResourceNotFoundException(1L));

        mockMvc.perform(post("/api/stock/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                            {
                                            "type": "OUT",
                                            "reason": "SALE",
                                            "quantity": 2,
                                            "note": "I don't know",
                                            "productId": 1
                                            }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    public void shouldReturn400_whenJsonBodyIsMalformed() throws Exception{

        mockMvc.perform(post("/api/stock/movements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                            {
                                                "type": "OUT",
                                                "reason": "SALE",
                                                "quantity": 2,
                                                "note": "I don't know",
                                                "productId": ss
                                            }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    public void shouldReturn200WithPage_whenListingProductMovements() throws Exception{

        StockMovementResponse response1 = new StockMovementResponse(
                1L,
                MovementType.OUT,
                MovementReason.SALE,
                3,
                BigDecimal.valueOf(199.99),
                5,
                BigDecimal.valueOf(199.99),
                Instant.now(),
                "Test movement",
                1L
        );

        StockMovementResponse response2 = new StockMovementResponse(
                1L,
                MovementType.IN,
                MovementReason.CUSTOMER_RETURN,
                1,
                BigDecimal.valueOf(19.99),
                12,
                BigDecimal.valueOf(19.99),
                Instant.now(),
                "Test movement",
                1L
        );

        Page<StockMovementResponse> page = new PageImpl<>(List.of(response1, response2));

        Mockito.when(stockService.findByProductId(Mockito.eq(1L), Mockito.any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/products/1/movements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].type").value("OUT"))
                .andExpect(jsonPath("$.content[1].type").value("IN"));
    }

    @Test
    public void shouldReturn404_whenListingMovementsOfMissingProduct() throws Exception{

        Mockito.when(stockService.findByProductId(Mockito.eq(1L), Mockito.any(Pageable.class)))
                .thenThrow(new ResourceNotFoundException(1L));

        mockMvc.perform(get("/api/products/1/movements"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    public void shouldVerifySortValueIsOccurredAt() throws Exception{

        Mockito.when(stockService.findByProductId(Mockito.eq(1L), Mockito.any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/products/1/movements"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

        Mockito.verify(stockService).findByProductId(Mockito.eq(1L), captor.capture());

        Pageable pageable = captor.getValue();

        Sort.Order order = pageable.getSort().getOrderFor("occurredAt");

        assertNotNull(order);
        assertEquals(Sort.Direction.DESC, order.getDirection());
    }

    @Test
    public void shouldReturn201_whenAdjustmentCreatesMovement() throws Exception{

        StockMovementResponse response = new StockMovementResponse(
                1L,
                MovementType.IN,
                MovementReason.INVENTORY_ADJUSTMENT,
                1,
                BigDecimal.valueOf(19.99),
                11,
                BigDecimal.valueOf(19.99),
                Instant.now(),
                "Test movement",
                1L
        );

        Mockito.when(stockService.adjust(Mockito.any(StockAdjustmentRequest.class))).thenReturn(Optional.of(response));

        mockMvc.perform(post("/api/stock/adjustments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                              "productId": 1,
                              "countedQuantity": 10,
                              "note": "Test movement"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reason").value("INVENTORY_ADJUSTMENT"))
                .andExpect(jsonPath("$.type").value("IN"));
    }

    @Test
    public void shouldReturn204_whenNoMovementIsCreated() throws Exception{

        Mockito.when(stockService.adjust(Mockito.any(StockAdjustmentRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/stock/adjustments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                         {
                              "productId": 1,
                              "countedQuantity": 0,
                              "note": "Test movement"
                        }
                        """))
                .andExpect(status().isNoContent());
    }


    @Test
    public void shouldReturn400_whenCountedQuantityIsNegative() throws Exception{

        mockMvc.perform(post("/api/stock/adjustments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                          {
                              "productId": 1,
                              "countedQuantity": -1,
                              "note": "Test movement"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("countedQuantity"));
    }

    @Test
    public void shouldReturn404_whenReversingMissingMovement() throws Exception{

        Mockito.when(stockService.reverse(1L))
                .thenThrow(new ResourceNotFoundException(1L));

        mockMvc.perform(post("/api/stock/movements/1/reversal"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    public void shouldReturn422_whenMovementIsNotReversible() throws Exception {

        Mockito.when(stockService.reverse(1L))
                .thenThrow(new BusinessRuleException(ErrorCode.MOVEMENT_NOT_REVERSIBLE, "Movement is not reversible"));

        mockMvc.perform(post("/api/stock/movements/1/reversal"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("MOVEMENT_NOT_REVERSIBLE"));

    }

    @Test
    public void shouldReturn201_whenMovementIsReversed() throws Exception{

        StockMovementResponse response = new StockMovementResponse(
                2L,
                MovementType.OUT,
                MovementReason.REVERSAL,
                10,
                BigDecimal.valueOf(19.99),
                0,
                BigDecimal.valueOf(19.99),
                Instant.now(),
                "Test movement",
                1L
        );

        Mockito.when(stockService.reverse(1L)).thenReturn(response);

        mockMvc.perform(post("/api/stock/movements/1/reversal"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.type").value("OUT"))
                .andExpect(jsonPath("$.reason").value("REVERSAL"));

    }

    @Test
    public void shouldReturn409_whenHasConflictError() throws Exception {

        Mockito.when(stockService.reverse(1L))
                .thenThrow(new ObjectOptimisticLockingFailureException(StockMovement.class, 1L));

        mockMvc.perform(post("/api/stock/movements/1/reversal"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONCURRENCY_CONFLICT"));

    }

    @Test
    public void shouldReturn409_whenDatabaseIsViolated() throws Exception {

        Mockito.when(stockService.reverse(1L))
                .thenThrow(new DataIntegrityViolationException("Database violated"));

        mockMvc.perform(post("/api/stock/movements/1/reversal"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DATABASE_RULE_VIOLATED"));

    }

}