package com.ruanlopes.stockflow.supplier;

import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.supplier.dto.SupplierCreateRequest;
import com.ruanlopes.stockflow.supplier.dto.SupplierResponse;
import com.ruanlopes.stockflow.supplier.dto.SupplierUpdateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private SupplierService supplierService;


    @Test
    public void shouldCreateSupplier_whenCnpjIsAvailable() {
        SupplierCreateRequest supplierCreateRequest = new SupplierCreateRequest(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "999999999");

        Mockito.when(supplierRepository.existsByCnpj("23456789012344")).thenReturn(false);

        Mockito.when(supplierRepository.save(Mockito.any(Supplier.class)))
                .thenAnswer(invocation -> {
                    Supplier supplierSaved = invocation.getArgument(0);
                    return supplierSaved;
                });

        SupplierResponse supplierResponse = supplierService.create(supplierCreateRequest);

        assertEquals("23456789012344", supplierResponse.cnpj());
        assertEquals("Drink LTDA", supplierResponse.name());
        assertEquals("drink@gmail.com", supplierResponse.email());
        assertEquals("999999999", supplierResponse.phone());


        Mockito.verify(supplierRepository).save(Mockito.any(Supplier.class));
    }

    @Test
    public void shouldNotCreateSupplier_whenCnpjAlreadyExists() {

        SupplierCreateRequest supplierCreateRequest = new SupplierCreateRequest(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999");

        Mockito.when(supplierRepository.existsByCnpj("23456789012344")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> supplierService.create(supplierCreateRequest));

        Mockito.verify(supplierRepository, Mockito.never()).save(Mockito.any(Supplier.class));

    }

    @Test
    public void shouldReturnSupplierResponse_whenIdIsAvailable() {

        Supplier supplier = new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999");


        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        SupplierResponse supplierResponse = supplierService.findById(1L);

        assertEquals("23456789012344", supplierResponse.cnpj());
        assertEquals("Drink LTDA", supplierResponse.name());
        assertEquals("drink@gmail.com", supplierResponse.email());
        assertEquals("9999999", supplierResponse.phone());

        Mockito.verify(supplierRepository).findById(1L);
    }

    @Test
    public void shouldReturnNotFoundException_whenIdNotExists() {

        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> supplierService.findById(1L));

        Mockito.verify(supplierRepository).findById(1L);
    }

    @Test
    public void shouldReturnUpdateSuccess_whenIdIsAvailable() {
        Supplier supplier = new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999");

        SupplierUpdateRequest supplierUpdateRequest = new SupplierUpdateRequest(
                "Coca Cola",
                "coca@gmail.com",
                "19191919");

        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        SupplierResponse supplierResponse = supplierService.update(1L, supplierUpdateRequest);

        assertEquals("Coca Cola", supplierResponse.name());
        assertEquals("23456789012344", supplierResponse.cnpj());
        assertEquals("coca@gmail.com", supplierResponse.email());
        assertEquals("19191919", supplierResponse.phone());
        assertEquals("Coca Cola", supplier.getName());

        Mockito.verify(supplierRepository).findById(1L);
    }

    @Test
    public void shouldReturnResourceNotFoundException_whenIdNotExistsToMethodUpdate() {

        SupplierUpdateRequest supplierUpdateRequest = new SupplierUpdateRequest(
                "Drink LTDA",
                "drink@gmail.com",
                "9999999");

        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> supplierService.update(1L, supplierUpdateRequest));

        Mockito.verify(supplierRepository).findById(1L);
    }

    @Test
    public void shouldDeactivate_whenIdExists() {

        Supplier supplier = new Supplier("Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999");

        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        supplierService.deactivate(1L);

        assertFalse(supplier.isActive());

        Mockito.verify(supplierRepository).findById(1L);
    }

    @Test
    public void shouldActiveSupplier_whenIdExists() {
        Supplier supplier = new Supplier("Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "9999999");

        supplier.deactivate();
        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        supplierService.activate(1L);


        assertTrue(supplier.isActive());

        Mockito.verify(supplierRepository).findById(1L);
    }

    @Test
    public void shouldThrowNotFound_whenActivatingUnknownId(){
        Mockito.when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> supplierService.activate(99L));

        Mockito.verify(supplierRepository).findById(99L);
    }

    @Test
    public void shouldThrowNotFound_whenDeactivatingUnknownId() {

        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> supplierService.deactivate(1L));

        Mockito.verify(supplierRepository).findById(1L);

    }


}