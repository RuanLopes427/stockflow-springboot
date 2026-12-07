package com.ruanlopes.stockflow.supplier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SupplierTest {

    @Test
    public void shouldBeActive_whenCreated(){
        Supplier supplier = new Supplier("Drink LTDA", "23456789012344", "drink@gmail.com", "3993939");

        assertEquals(true, supplier.isActive());
    }

    @Test
    public void shouldBecomeInactive_whenDeactivated(){
        Supplier supplier = new Supplier("Drink LTDA", "23456789012344", "drink@gmail.com", "3993939");

        supplier.deactivate();

        assertEquals(false, supplier.isActive());
    }

    @Test
    public void shouldBecomeActive_whenReactivated(){
        Supplier supplier = new Supplier("Drink LTDA", "23456789012344", "drink@gmail.com", "3993939");

        supplier.deactivate();
        supplier.activate();
        assertEquals(true, supplier.isActive());
    }

}