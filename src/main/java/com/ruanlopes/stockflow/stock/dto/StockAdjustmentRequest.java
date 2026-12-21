package com.ruanlopes.stockflow.stock.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record StockAdjustmentRequest(

        @NotNull(message = "The arguments cannot be empty")
        Long productId,

        @NotNull(message =  "The arguments cannot be empty")
        @PositiveOrZero
        Integer countedQuantity,

        @Size(max = 200)
        String note
) {}
