package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.stock.dto.StockMovementRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementResponse;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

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
}