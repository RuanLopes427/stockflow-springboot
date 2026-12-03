package com.ruanlopes.stockflow.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest (
        @NotBlank(message = "The arguments cannot be empty or contain white spaces")
        @Pattern(
                regexp = "^\\S(.*\\S)?$",
                message = "The field cannot begin or end with blank spaces")
        @Size(min = 2, max = 60)
        String name) {
}
