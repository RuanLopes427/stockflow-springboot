package com.ruanlopes.stockflow.supplier.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SupplierCreateRequestTest {

    @Test
    public void shouldRemoveMask_whenCnpjIsFormatted() {

        SupplierCreateRequest supplier = new SupplierCreateRequest(
                "Drinks LTDA",
                "11.222.333/0001-81",
                "drink@gmail.com",
                "29292929"
        );

        assertEquals("11222333000181", supplier.cnpj());
    }

    @Test
    public void shouldConvertToUpperCase_whenCnpjHasLowercaseLetters(){
        SupplierCreateRequest supplier = new SupplierCreateRequest(
                "Drinks LTDA",
                "12abc34501de35",
                "drink@gmail.com",
                "29292929"
        );

        assertEquals("12ABC34501DE35", supplier.cnpj());
    }

    @Test
    public void shouldKeepNull_whenCnpjIsMissing(){
        SupplierCreateRequest supplier = new SupplierCreateRequest(
                "Drinks LTDA",
                null,
                "drink@gmail.com",
                "99299292"
        );

        assertEquals(null, supplier.cnpj());
    }
}