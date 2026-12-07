package com.ruanlopes.stockflow.supplier;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SupplierRepositoryTest {

    @Autowired
    private SupplierRepository supplierRepository;

    @Test
    public void shouldFindCnpj_whenSupplierHasIt(){

        Supplier supplier = new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999"
        );

        supplierRepository.save(supplier);
        boolean result = supplierRepository.existsByCnpj(supplier.getCnpj());
        assertTrue(result);
    }

    @Test
    public void shouldNotFindCnpj_whenNoSuppliersHasIt(){
        Supplier supplier = new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999"
        );

        boolean result = supplierRepository.existsByCnpj(supplier.getCnpj());

        assertFalse(result);
    }

    @Test
    public void shouldRejectDuplicateCnpj_atDatabaseLevel(){
        Supplier supplier = new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999"
        );
        supplierRepository.saveAndFlush(supplier);

        Supplier supplier1 = new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999"
        );
        assertThrows(DataIntegrityViolationException.class, () -> supplierRepository.saveAndFlush(supplier1));
    }

    @Test
    public void shouldFillCreatedAt_whenSupplierIsSaved(){
        Supplier supplier = new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999"
        );

        assertNull(supplier.getCreatedAt());

        supplier = supplierRepository.save(supplier);

        assertNotNull(supplier.getCreatedAt());

    }
}