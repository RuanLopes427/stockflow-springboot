package com.ruanlopes.stockflow.product.dto;
import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.category.dto.CategoryResponse;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        UnitOfMeasure unit,
        BigDecimal salePrice,
        BigDecimal averageCost,
        Integer currentStock ,
        Integer minimumStock,
        boolean active,
        Instant createdAt,
        Instant updatedAt,
        boolean lowStock,
        CategoryResponse category
        ) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getUnit(),
                product.getSalePrice(),
                product.getAverageCost(),
                product.getCurrentStock(),
                product.getMinimumStock(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt(),
                product.isLowStock(),
                CategoryResponse.from(product.getCategory()));
    }
}
