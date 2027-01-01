package com.ruanlopes.stockflow.purchase.dto;

import com.ruanlopes.stockflow.purchase.PurchaseOrderItem;

import java.math.BigDecimal;

public record PurchaseOrderItemResponse(
        Long id,
        Long productId,
        String productSku,
        String productName,
        Integer quantity,
        BigDecimal unitCost,
        BigDecimal subtotal
)
{
    public static PurchaseOrderItemResponse from (PurchaseOrderItem item){
        return new PurchaseOrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getSku(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitCost(),
                item.getSubtotal()
        );
    }
}
