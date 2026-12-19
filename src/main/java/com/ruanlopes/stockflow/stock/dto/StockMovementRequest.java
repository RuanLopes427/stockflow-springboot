package com.ruanlopes.stockflow.stock.dto;

import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StockMovementRequest(

        @NotNull(message = "The arguments cannot be empty")
        MovementType type,

        @NotNull(message = "The arguments cannot be empty")
        MovementReason reason,

        @Positive(message = "The argument must be positive")
        @NotNull(message = "The arguments cannot be empty")
        Integer quantity,

        @Size(max = 200)
        String note,

        @NotNull(message = "The arguments cannot be empty")
        Long productId
) {}
