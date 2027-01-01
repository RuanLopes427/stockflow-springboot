package com.ruanlopes.stockflow.purchase.dto;

import jakarta.validation.constraints.NotNull;

public record PurchaseOrderCreateRequest(
        @NotNull(message = "The arguments cannot be empty")
        Long supplierId
) {}
