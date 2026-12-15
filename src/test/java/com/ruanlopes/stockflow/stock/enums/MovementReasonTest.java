package com.ruanlopes.stockflow.stock.enums;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class MovementReasonTest {


    @ParameterizedTest
    @CsvSource({
            "PURCHASE_RECEIPT, IN, true",
            "PURCHASE_RECEIPT, OUT, false",
            "CUSTOMER_RETURN, IN, true",
            "CUSTOMER_RETURN, OUT, false",
            "SALE, OUT, true",
            "SALE, IN, false",
            "LOSS, OUT, true",
            "LOSS, IN, false",
            "INTERNAL_USE, OUT, true",
            "INTERNAL_USE, IN, false",
            "INVENTORY_ADJUSTMENT, OUT, true",
            "INVENTORY_ADJUSTMENT, IN, true",
            "REVERSAL, OUT, true",
            "REVERSAL, IN, true",
    })
    public void shouldReturnCorrectLineAllows(MovementReason movementReason,
                                              MovementType movementType,
                                              boolean expected){

        boolean result = movementReason.allows(movementType);

        assertEquals(expected, result);
    }

    @ParameterizedTest
    @CsvSource({
            "PURCHASE_RECEIPT, false",
            "CUSTOMER_RETURN, true",
            "SALE, true",
            "LOSS, true",
            "INTERNAL_USE, true",
            "INVENTORY_ADJUSTMENT, false",
            "REVERSAL, false"
    })
    public void shouldReturnCorrectLineIsManual(MovementReason movementReason,
                                                boolean expected){

        boolean result = movementReason.isManual();

        assertEquals(expected, result);
    }

}