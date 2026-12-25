package com.ruanlopes.stockflow.stock.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MovementTypeTest {

    @Test
    public void shouldReturnOppositeType(){

        MovementType type = MovementType.IN.opposite();
        MovementType type1 = MovementType.OUT.opposite();

        assertEquals(MovementType.OUT, type);
        assertEquals(MovementType.IN, type1);
    }

}