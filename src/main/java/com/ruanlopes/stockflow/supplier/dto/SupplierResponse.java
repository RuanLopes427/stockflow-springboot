package com.ruanlopes.stockflow.supplier.dto;

import com.ruanlopes.stockflow.supplier.Supplier;

import java.time.Instant;

public record SupplierResponse(
        Long id,
        String name,
        String cnpj,
        String email,
        String phone,
        boolean active,
        Instant createdAt
) {

    public static SupplierResponse from(Supplier supplier){
        return new SupplierResponse(supplier.getId(),
                supplier.getName(),
                supplier.getCnpj(),
                supplier.getEmail(),
                supplier.getPhone(),
                supplier.isActive(),
                supplier.getCreatedAt());
    }
}
