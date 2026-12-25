package com.ruanlopes.stockflow.stock.dto;

import com.ruanlopes.stockflow.stock.StockMovement;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;

import java.math.BigDecimal;
import java.time.Instant;

public record StockMovementResponse(

        Long id,
        MovementType type,
        MovementReason reason,
        Integer quantity,
        BigDecimal unitCost,
        Integer balanceAfter,
        BigDecimal averageCostAfter,
        Instant occurredAt,
        String note,
        Long productId
) {

    public static StockMovementResponse from(StockMovement stockMovement) {
        return new StockMovementResponse(stockMovement.getId(),
                stockMovement.getType(),
                stockMovement.getReason(),
                stockMovement.getQuantity(),
                stockMovement.getUnitCost(),
                stockMovement.getBalanceAfter(),
                stockMovement.getAverageCostAfter(),
                stockMovement.getOccurredAt(),
                stockMovement.getNote(),
                stockMovement.getProduct().getId());
    }
}
