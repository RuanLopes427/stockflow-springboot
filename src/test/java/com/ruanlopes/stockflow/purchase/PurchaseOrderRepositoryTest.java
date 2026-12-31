package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.supplier.Supplier;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PurchaseOrderRepositoryTest {

    @Autowired
    private PurchaseOrderRepository orderRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    public void shouldCheckItemSaved_whenSaveOrder() {

        PurchaseOrder purchaseOrder = buildPurchaseOrder();
        PurchaseOrderItem item = purchaseOrder.addItem(buildProduct(), 3, BigDecimal.valueOf(200.00));

        testEntityManager.persistAndFlush(purchaseOrder);
        testEntityManager.clear();

        PurchaseOrder persistOrder = testEntityManager.find(PurchaseOrder.class, purchaseOrder.getId());

        assertNotNull(persistOrder);
        assertEquals(item.getId(), persistOrder.getItems().getFirst().getId());
        assertEquals(item.getQuantity(), persistOrder.getItems().getFirst().getQuantity());
    }

    @Test
    public void shouldRemoveItemKeepingOrder() {

        Category category = new Category("Televisions");
        testEntityManager.persistAndFlush(category);

        Product product = new Product(
                "SMART-002",
                "Smartphone Samsung",
                "Smartphone Samsung Galaxy 256GB",
                UnitOfMeasure.UN,
                new BigDecimal("2499.90"),
                5,
                category
        );
        testEntityManager.persistAndFlush(product);

        PurchaseOrder purchaseOrder = buildPurchaseOrder();
        PurchaseOrderItem item1 = purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(399.00));

        PurchaseOrderItem item2 = purchaseOrder.addItem(product, 4, BigDecimal.valueOf(1000.00));

        testEntityManager.persistAndFlush(purchaseOrder);
        testEntityManager.clear();

        PurchaseOrder persistOrder = testEntityManager.find(PurchaseOrder.class, purchaseOrder.getId());

        assertNotNull(persistOrder);
        assertEquals(item1.getId(), persistOrder.getItems().getFirst().getId());
        assertEquals(item2.getId(), persistOrder.getItems().getLast().getId());
        assertEquals(2, persistOrder.getItems().size());

        persistOrder.removeItem(item1.getId());
        testEntityManager.flush();
        testEntityManager.clear();

        persistOrder = testEntityManager.find(PurchaseOrder.class, purchaseOrder.getId());
        assertNotNull(persistOrder);
        assertEquals(1, persistOrder.getItems().size());
        assertEquals(item2.getId(), persistOrder.getItems().getFirst().getId());
    }

    @Test
    public void shouldNotPersist_whenDuplicateProduct() {
        Product product = buildProduct();

        PurchaseOrder purchaseOrder = buildPurchaseOrder();

        purchaseOrder.addItem(product, 1, BigDecimal.valueOf(100.00));

        testEntityManager.persistAndFlush(purchaseOrder);

        PurchaseOrderItem item2 = new PurchaseOrderItem(product, 10, BigDecimal.valueOf(100.000), purchaseOrder);

        ConstraintViolationException e =
                assertThrows(ConstraintViolationException.class,
                        () -> testEntityManager.persistAndFlush(item2));

        assertTrue(e.getMessage().contains("uq_purchase_order_item"));

    }

    @Test
    public void shouldNotAddItem_whenReloadedOrderAlreadyHasProduct() {

        Product product = buildProduct();

        PurchaseOrder purchaseOrder = buildPurchaseOrder();
        purchaseOrder.addItem(product, 2, BigDecimal.valueOf(100.00));

        testEntityManager.persistAndFlush(purchaseOrder);
        testEntityManager.clear();

        PurchaseOrder persistOrder = testEntityManager.find(PurchaseOrder.class, purchaseOrder.getId());
        assertEquals(1, persistOrder.getItems().size()); //  Carrega os itens

        Product persistProduct = testEntityManager.find(Product.class, product.getId());

        BusinessRuleException e = assertThrows(
                BusinessRuleException.class,
                () -> persistOrder.addItem(persistProduct, 10, BigDecimal.valueOf(550.00)));

        assertEquals(ErrorCode.DUPLICATE_ORDER_ITEM, e.getCode());
        assertEquals(1, persistOrder.getItems().size());

    }

    public PurchaseOrder buildPurchaseOrder() {

        Supplier supplier = new Supplier(
                "SupplierTest",
                "12345678901234",
                "test@gmail.com",
                "929292922");
        testEntityManager.persistAndFlush(supplier);
        return new PurchaseOrder(supplier);
    }

    private Product buildProduct() {
        Category category = new Category("Electronics");
        testEntityManager.persistAndFlush(category);

        Product product = new Product(
                "SMART-001",
                "Smartphone Samsung",
                "Smartphone Samsung Galaxy 256GB",
                UnitOfMeasure.UN,
                new BigDecimal("2499.90"),
                5,
                category
        );
        testEntityManager.persistAndFlush(product);
        return product;
    }
}