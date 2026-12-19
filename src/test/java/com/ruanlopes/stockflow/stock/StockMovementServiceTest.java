package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.ProductRepository;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.stock.dto.StockMovementRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementResponse;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.invoke.StringConcatException;
import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class StockMovementServiceTest {

    @Mock
    private StockMovementRepository stockRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private StockMovementService stockService;

    @Test
    public void shouldDecreaseStockAtAverageCost_whenSale() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Electronics"));
        product.increaseStock(10, BigDecimal.valueOf(5.0000));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        Mockito.when(stockRepository.save(Mockito.any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockMovementRequest request = new StockMovementRequest(
                MovementType.OUT,
                MovementReason.SALE,
                3,
                null,
                1L
        );

        StockMovementResponse response = stockService.register(request);

        assertEquals(7, product.getCurrentStock());
        assertEquals(7, response.balanceAfter());
        assertEquals(0, BigDecimal.valueOf(5.0000).compareTo(response.unitCost()));
    }


    @Test
    public void shouldIncreaseStockKeepingAverageCost_whenCustomerReturn() {

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Electronics")
        );

        product.increaseStock(10, BigDecimal.valueOf(100.99));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Mockito.when(stockRepository.save(Mockito.any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockMovementRequest request = new StockMovementRequest(
                MovementType.IN,
                MovementReason.CUSTOMER_RETURN,
                2,
                null,
                1L
        );

        StockMovementResponse response = stockService.register(request);

        assertEquals(12, product.getCurrentStock());
        assertEquals(0, BigDecimal.valueOf(100.99).compareTo(product.getAverageCost()));
        assertEquals(0, BigDecimal.valueOf(100.99).compareTo(response.unitCost()));

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);

        Mockito.verify(stockRepository).save(captor.capture());

        StockMovement capturedMovement = captor.getValue();

        assertEquals(MovementType.IN, capturedMovement.getType());
        assertEquals(MovementReason.CUSTOMER_RETURN, capturedMovement.getReason());
        assertEquals(2, capturedMovement.getQuantity());
        assertEquals(0, BigDecimal.valueOf(100.99).compareTo(capturedMovement.getUnitCost()));
        assertEquals(product, capturedMovement.getProduct());
    }


    @Test
    public void shouldNotRegister_whenReasonIsNotManual() {

        StockMovementRequest request = new StockMovementRequest(
                MovementType.IN,
                MovementReason.PURCHASE_RECEIPT,
                2,
                null,
                1L);

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> stockService.register(request));

        assertEquals(ErrorCode.INVALID_MOVEMENT_REASON, e.getCode());

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));
    }

    @Test
    public void shouldNotRegister_whenReasonDoesNotAllowType() {

        StockMovementRequest request = new StockMovementRequest(
                MovementType.IN,
                MovementReason.SALE,
                2,
                null,
                1L
        );

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> stockService.register(request));

        assertEquals(ErrorCode.INVALID_MOVEMENT_REASON, e.getCode());

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));
    }

    @Test
    public void shouldNotRegister_whenProductDoesNotExist() {

        StockMovementRequest request = new StockMovementRequest(
                MovementType.OUT,
                MovementReason.SALE,
                2,
                null,
                1L
        );

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> stockService.register(request));

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));
    }

    @Test
    public void shouldNotRegister_whenQuantityIsGreaterThanStock() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                10,
                new Category("Electronics"));
        product.increaseStock(10, BigDecimal.valueOf(19.0000));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        StockMovementRequest request = new StockMovementRequest(
                MovementType.OUT,
                MovementReason.SALE,
                11,
                null,
                1L
        );
        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> stockService.register(request));
        assertEquals(ErrorCode.INSUFFICIENT_STOCK, e.getCode());

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));
    }
}