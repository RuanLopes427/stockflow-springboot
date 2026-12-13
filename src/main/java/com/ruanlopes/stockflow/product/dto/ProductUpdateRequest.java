package com.ruanlopes.stockflow.product.dto;

import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductUpdateRequest(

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

        @NotNull(message = "The arguments cannot be empty")
        Long categoryId
) {}
