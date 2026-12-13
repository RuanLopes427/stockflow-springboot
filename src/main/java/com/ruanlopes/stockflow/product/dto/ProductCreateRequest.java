package com.ruanlopes.stockflow.product.dto;

import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductCreateRequest (

        @NotBlank(message = "The arguments cannot be empty or contain white spaces")
        @Pattern(
                regexp = "^[A-Z0-9-]{3,30}$",
                message = "Must be 3 to 30 characters long and contain only uppercase letters, numbers, and hyphens"
        )
        String sku,

        @NotBlank(message = "The arguments cannot be empty or contain white spaces")
        @Size(min = 2, max = 120)
        @Pattern(
                regexp = "^\\S(.*\\S)?$",
                message = "The field cannot begin or end with blank spaces")
        String name,

        @Size(max = 500)
        String description,

        @NotNull(message = "The arguments cannot be empty")
        UnitOfMeasure unit,

        @NotNull(message = "The arguments cannot be empty")
        @Positive
        @Digits(integer = 10, fraction = 2)
        BigDecimal salePrice,

        @NotNull(message = "The arguments cannot be empty")
        @PositiveOrZero(message = "The argument should be positive or zero")
        Integer minimumStock,

        @NotNull(message =  "The arguments cannot be empty")
        Long categoryId
){

    public ProductCreateRequest{
        if (sku != null){
            sku = sku.trim().toUpperCase();
        }
    }
}
