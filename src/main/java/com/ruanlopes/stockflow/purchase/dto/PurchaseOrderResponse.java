package com.ruanlopes.stockflow.purchase.dto;

import com.ruanlopes.stockflow.purchase.PurchaseOrder;
import com.ruanlopes.stockflow.purchase.enums.PurchaseOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PurchaseOrderResponse(
        Long id,
        PurchaseOrderStatus status,
        Long supplierId,
        String supplierName,
        Instant createdAt,
        Instant placedAt,
        Instant receivedAt,
        List<PurchaseOrderItemResponse> items,
        BigDecimal total
        )
{
    public static PurchaseOrderResponse from (PurchaseOrder purchaseOrder){
        return new PurchaseOrderResponse(
                purchaseOrder.getId(),
                purchaseOrder.getStatus(),
                purchaseOrder.getSupplier().getId(),
                purchaseOrder.getSupplier().getName(),
                purchaseOrder.getCreatedAt(),
                purchaseOrder.getPlacedAt(),
                purchaseOrder.getReceivedAt(),
                purchaseOrder.getItems().stream().map(PurchaseOrderItemResponse::from).toList(),
                purchaseOrder.getTotal()
        );

    }
}
