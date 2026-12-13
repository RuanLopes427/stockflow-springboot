package com.ruanlopes.stockflow.product.dto;

import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductCreateRequestTest {

    @Test
    public void shouldTreat_whenSkuIsNotFormated(){
        ProductCreateRequest productCreateRequest = new ProductCreateRequest(
                " abc10101",
                "TV",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(1500.00),
                10,
                1L
        );

        assertEquals("ABC10101", productCreateRequest.sku());
    }

    @Test
    public void shouldReturnSkuNull_whenInstancedNull(){
        ProductCreateRequest productCreateRequest = new ProductCreateRequest(
                null,
                "TV",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(1500.00),
                10,
                1L
        );

        assertNull(productCreateRequest.sku());

    }

}