package com.ruanlopes.stockflow.supplier.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CNPJ;

public record SupplierCreateRequest(
        @Size(min = 2, max =  120)
        @NotBlank(message = "The arguments cannot be empty or contain white spaces")
        @Pattern(
                regexp = "^\\S(.*\\S)?$",
                message = "The field cannot begin or end with blank spaces")
        String name,

        @NotBlank(message = "The arguments cannot be empty or contain white spaces")
        @Pattern(
                regexp = "^\\S(.*\\S)?$",
                message = "The field cannot begin or end with blank spaces")
        @CNPJ(format = CNPJ.Format.ALPHANUMERIC)
        String cnpj,

        @Email
        @Size(max = 254)
        String email,

        @Size(max = 20)
        String phone

) {

        public SupplierCreateRequest{
                if (cnpj != null) {
                      cnpj = cnpj
                              .trim()
                              .toUpperCase()
                              .replace("/", "")
                              .replace("-", "")
                              .replace(".", "");
                }
        }
}
