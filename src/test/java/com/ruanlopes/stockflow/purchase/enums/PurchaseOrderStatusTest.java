package com.ruanlopes.stockflow.purchase.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class PurchaseOrderStatusTest {

    @ParameterizedTest
    @CsvSource({
            "DRAFT, PLACED, true",
            "DRAFT, DRAFT, false",
            "DRAFT, CANCELED, true",
            "DRAFT, RECEIVED, false",
            "PLACED, RECEIVED, true",
            "PLACED, CANCELED, true",
            "PLACED, DRAFT, false",
            "PLACED, PLACED, false",
            "CANCELED, DRAFT, false",
            "CANCELED, PLACED, false",
            "CANCELED, RECEIVED, false",
            "CANCELED, CANCELED, false",
            "RECEIVED, DRAFT, false",
            "RECEIVED, PLACED, false",
            "RECEIVED, RECEIVED, false",
            "RECEIVED, CANCELED, false",
    })
    public void shouldAllowOnlyValidTransitions(PurchaseOrderStatus actual,
                                                  PurchaseOrderStatus target,
                                                  boolean expected){

        boolean result = actual.canChangeTo(target);
        assertEquals(expected, result);
    }

}