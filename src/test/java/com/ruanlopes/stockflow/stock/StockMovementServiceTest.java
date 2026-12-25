package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.ProductRepository;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.stock.dto.StockAdjustmentRequest;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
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

    @Test
    public void shouldReturnMovementsPage_whenProductExists() {

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);

        StockMovement stockMovement1 = new StockMovement(MovementType.IN,
                MovementReason.PURCHASE_RECEIPT,
                2,
                BigDecimal.valueOf(5.0012),
                "Test movement",
                product);

        StockMovement stockMovement2 = new StockMovement(MovementType.OUT,
                MovementReason.SALE,
                4,
                BigDecimal.valueOf(1999.99),
                "Test movement",
                product);

        Page<StockMovement> page = new PageImpl<>(List.of(stockMovement1, stockMovement2), Pageable.unpaged(), 5);

        Mockito.when(productRepository.existsById(1L)).thenReturn(true);
        Mockito.when(stockRepository.findByProductId(1L, Pageable.unpaged())).thenReturn(page);

        Page<StockMovementResponse> movements = stockService.findByProductId(1L, Pageable.unpaged());

        assertEquals(2, movements.getNumberOfElements());
        assertEquals(5, movements.getTotalElements());
        assertEquals(MovementReason.PURCHASE_RECEIPT, movements.getContent().getFirst().reason());
        assertEquals(MovementReason.SALE, movements.getContent().getLast().reason());

    }

    @Test
    public void shouldReturnErrorNotFound_whenProductNotExists() {

        Mockito.when(productRepository.existsById(1L)).thenReturn(false);

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () -> stockService.findByProductId(1L, Pageable.unpaged()));

        Mockito.verify(stockRepository, Mockito.never()).findByProductId(1L, Pageable.unpaged());
    }

    @Test
    public void shouldCreateOutAdjustment_whenCountIsBelowStock() {

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);
        product.increaseStock(12, BigDecimal.valueOf(123.099));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        StockAdjustmentRequest adjustmentRequest = new StockAdjustmentRequest(1L, 10, "Test adjust");

        StockMovementResponse response = stockService.adjust(adjustmentRequest).orElseThrow(() -> new ResourceNotFoundException(1L));

        assertEquals(2, response.quantity());
        assertEquals(MovementType.OUT, response.type());
        assertEquals(MovementReason.INVENTORY_ADJUSTMENT, response.reason());
        assertEquals(10, product.getCurrentStock());
    }

    @Test
    public void shouldCreateInAdjustment_whenCountIsAboveStock() {

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);
        product.increaseStock(10, BigDecimal.valueOf(100.0000));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        StockAdjustmentRequest adjustmentRequest = new StockAdjustmentRequest(1L, 11, "Test adjust");

        StockMovementResponse response = stockService.adjust(adjustmentRequest).orElseThrow(() -> new ResourceNotFoundException(1L));

        assertEquals(1, response.quantity());
        assertEquals(11, product.getCurrentStock());
        assertEquals(MovementType.IN, response.type());
        assertEquals(MovementReason.INVENTORY_ADJUSTMENT, response.reason());
    }

    @Test
    public void shouldNotCreateAdjustment_whenCountEqualsStock() {

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);
        product.increaseStock(10, BigDecimal.valueOf(100.0000));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        StockAdjustmentRequest adjustmentRequest = new StockAdjustmentRequest(1L, 10, "Test adjust");

        Optional<StockMovementResponse> response = stockService.adjust(adjustmentRequest);

        assertEquals(Optional.empty(), response);
        assertEquals(10, product.getCurrentStock());

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));
    }

    @Test
    public void shouldNotAdjust_whenProductDoesNotExist() {

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.empty());

        StockAdjustmentRequest adjustmentRequest = new StockAdjustmentRequest(1L, 10, "Test adjust");

        assertThrows(ResourceNotFoundException.class, () -> stockService.adjust(adjustmentRequest));

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));
    }

    @Test
    public void shouldReturnErrorNotFound_whenMovementNotExists() {

        Mockito.when(stockRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> stockService.reverse(1L));

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));
    }

    @Test
    public void shouldReturnBusinessError_whenMovementAlreadyReversed() {

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);

        StockMovement stockMovement = new StockMovement(MovementType.IN,
                MovementReason.CUSTOMER_RETURN,
                2,
                BigDecimal.valueOf(5.0012),
                "Test movement",
                product);

        ReflectionTestUtils.setField(stockMovement, "id", 1L);

        Mockito.when(stockRepository.findById(1L)).thenReturn(Optional.of(stockMovement));

        Mockito.when(stockRepository.existsByReversedMovementId(1L)).thenReturn(true);

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> stockService.reverse(1L));

        assertEquals(ErrorCode.MOVEMENT_NOT_REVERSIBLE, e.getCode());
        assertEquals("Movement already reversed", e.getMessage());

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));

    }

    @Test
    public void shouldReturnBusinessError_whenMovementIsNotTheLastMovement() {

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);
        ReflectionTestUtils.setField(product, "id", 1L);

        StockMovement stockMovement = new StockMovement(MovementType.OUT,
                MovementReason.SALE,
                2,
                BigDecimal.valueOf(5.0012),
                "Test movement",
                product);
        ReflectionTestUtils.setField(stockMovement, "id", 1L);

        Mockito.when(stockRepository.findById(1L)).thenReturn(Optional.of(stockMovement));
        Mockito.when(stockRepository.existsByReversedMovementId(1L)).thenReturn(false);

        StockMovement lastStockMovement = new StockMovement(MovementType.IN,
                MovementReason.CUSTOMER_RETURN,
                10,
                BigDecimal.valueOf(5.0012),
                "Test movement",
                product);
        ReflectionTestUtils.setField(lastStockMovement, "id", 2L);

        Mockito.when(stockRepository.findFirstByProductIdOrderByIdDesc(1L)).thenReturn(Optional.of(lastStockMovement));

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> stockService.reverse(1L));
        assertEquals(ErrorCode.MOVEMENT_NOT_REVERSIBLE, e.getCode());
        assertEquals("This movement is not the last product movement", e.getMessage());

        Mockito.verify(stockRepository, Mockito.never()).save(Mockito.any(StockMovement.class));
    }

    @Test
    public void shouldReturnSuccessCreateReverseMovement() {

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);
        ReflectionTestUtils.setField(product, "id", 1L);

        StockMovement stockMovement = new StockMovement(MovementType.OUT,
                MovementReason.SALE,
                2,
                BigDecimal.valueOf(5.0012),
                "Test movement",
                product);
        ReflectionTestUtils.setField(stockMovement, "id", 1L);

        Mockito.when(stockRepository.findById(1L))
                .thenReturn(Optional.of(stockMovement));

        Mockito.when(stockRepository.existsByReversedMovementId(1L))
                .thenReturn(false);

        Mockito.when(stockRepository.findFirstByProductIdOrderByIdDesc(1L))
                .thenReturn(Optional.of(stockMovement));

        product.increaseStock(22, BigDecimal.valueOf(58.9090));
        StockMovement previousMovement = new StockMovement(MovementType.IN,
                MovementReason.CUSTOMER_RETURN,
                5,
                BigDecimal.valueOf(29.0012),
                "Test movement",
                product);

        Mockito.when(stockRepository.findFirstByProductIdAndIdLessThanOrderByIdDesc(1L, 1L))
                .thenReturn(Optional.of(previousMovement));

        Mockito.when(stockRepository.save(Mockito.any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockMovementResponse response = stockService.reverse(1L);

        assertEquals(MovementReason.REVERSAL, response.reason());
        assertEquals(MovementType.IN, response.type());
        assertEquals(22, response.balanceAfter());
        assertEquals(0, BigDecimal.valueOf(58.9090).compareTo(response.averageCostAfter()));
        assertEquals(0, stockMovement.getBalanceAfter());
        assertEquals(BigDecimal.ZERO, stockMovement.getAverageCostAfter());

        Mockito.verify(stockRepository).save(Mockito.any(StockMovement.class));
    }

    @Test
    public void shouldReturnSuccessCreateReversedMovement_whenPreviousNotExists(){

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);
        ReflectionTestUtils.setField(product, "id", 1L);

        StockMovement stockMovement = new StockMovement(MovementType.OUT,
                MovementReason.SALE,
                2,
                BigDecimal.valueOf(5.0012),
                "Test movement",
                product);
        ReflectionTestUtils.setField(stockMovement, "id", 1L);

        Mockito.when(stockRepository.findById(1L))
                .thenReturn(Optional.of(stockMovement));

        Mockito.when(stockRepository.existsByReversedMovementId(1L))
                .thenReturn(false);

        Mockito.when(stockRepository.findFirstByProductIdOrderByIdDesc(1L))
                .thenReturn(Optional.of(stockMovement));

        Mockito.when(stockRepository.findFirstByProductIdAndIdLessThanOrderByIdDesc(1L, 1L))
                .thenReturn(Optional.empty());

        Mockito.when(stockRepository.save(Mockito.any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockMovementResponse response = stockService.reverse(1L);

        assertEquals(0, response.balanceAfter());
        assertEquals(BigDecimal.ZERO, response.averageCostAfter());
        assertEquals(MovementReason.REVERSAL, response.reason());
        assertEquals(MovementType.IN, response.type());

        Mockito.verify(stockRepository).save(Mockito.any(StockMovement.class));
    }

}