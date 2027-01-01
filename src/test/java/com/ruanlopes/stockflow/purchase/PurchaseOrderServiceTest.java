package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderCreateRequest;
import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderResponse;
import com.ruanlopes.stockflow.purchase.enums.PurchaseOrderStatus;
import com.ruanlopes.stockflow.supplier.Supplier;
import com.ruanlopes.stockflow.supplier.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private PurchaseOrderService purchaseOrderService;

    @Test
    public void shouldCreateOrder_whenSupplierIsActive() {

        Supplier supplier = new Supplier(
                "SupplierTest",
                "12345678901234",
                "test@gmail.com",
                "010011010");

        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        Mockito.when(purchaseOrderRepository.save(Mockito.any(PurchaseOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseOrderCreateRequest request = new PurchaseOrderCreateRequest(1L);

        PurchaseOrderResponse response = purchaseOrderService.create(request);

        assertEquals(PurchaseOrderStatus.DRAFT, response.status());
        assertEquals(supplier.getName(), response.supplierName());
    }

    @Test
    public void shouldNotCreateOrder_whenSupplierDoesNotExist(){

        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.empty());

        PurchaseOrderCreateRequest request = new PurchaseOrderCreateRequest(1L);

        assertThrows(ResourceNotFoundException.class, () -> purchaseOrderService.create(request));

        Mockito.verify(purchaseOrderRepository, Mockito.never()).save(Mockito.any(PurchaseOrder.class));
    }

    @Test
    public void shouldNotCreateOrder_whenSupplierIsInactive(){

        Supplier supplier = new Supplier(
                "SupplierTest",
                "12345678901234",
                "test@gmail.com",
                "010011010");
        supplier.deactivate();

        Mockito.when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        PurchaseOrderCreateRequest request = new PurchaseOrderCreateRequest(1L);

        BusinessRuleException e =
                assertThrows(BusinessRuleException.class,
                        () -> purchaseOrderService.create(request));

        assertEquals(ErrorCode.SUPPLIER_INACTIVE, e.getCode());

        Mockito.verify(purchaseOrderRepository, Mockito.never())
                .save(Mockito.any(PurchaseOrder.class));
    }

    @Test
    public void shouldReturnOrderWithItems_whenIdExists(){

        Category category = new Category("Electronics");

        Product product = new Product(
                "SMART-001",
                "Smartphone Samsung",
                "Smartphone Samsung Galaxy 256GB",
                UnitOfMeasure.UN,
                new BigDecimal("2499.90"),
                5,
                category
        );

        Product product1 = new Product(
                "SMART-002",
                "Smartphone Samsung",
                "Smartphone Samsung Galaxy 256GB",
                UnitOfMeasure.UN,
                new BigDecimal("2499.90"),
                5,
                category
        );

        Supplier supplier = new Supplier(
                "SupplierTest",
                "12345678901234",
                "test@gmail.com",
                "010011010");

        PurchaseOrder purchaseOrder = new PurchaseOrder(supplier);
        purchaseOrder.addItem(product, 10, BigDecimal.valueOf(1000.00));
        purchaseOrder.addItem(product1, 25, BigDecimal.valueOf(7000.00));

        Mockito.when(purchaseOrderRepository.findById(1L)).thenReturn(Optional.of(purchaseOrder));

        PurchaseOrderResponse response = purchaseOrderService.findById(1L);

        assertEquals(PurchaseOrderStatus.DRAFT, response.status());
        assertEquals(supplier.getName(), response.supplierName());
        assertEquals(2, response.items().size());
        assertEquals(0, BigDecimal.valueOf(185000.00).compareTo(response.total()));
    }

    @Test
    public void shouldThrowNotFound_whenOrderDoesNotExist(){

        Mockito.when(purchaseOrderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> purchaseOrderService.findById(1L));
    }

}