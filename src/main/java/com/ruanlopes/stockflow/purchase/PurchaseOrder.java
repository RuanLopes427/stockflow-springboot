package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.purchase.enums.PurchaseOrderStatus;
import com.ruanlopes.stockflow.supplier.Supplier;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseOrderStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant placedAt;
    private Instant receivedAt;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItem> items = new ArrayList<>();

    @PrePersist
    void onCreate(){
        createdAt = Instant.now();
    }

    protected PurchaseOrder(){
    }

    public PurchaseOrder(Supplier supplier) {
        if (!supplier.isActive()) {
            throw new BusinessRuleException(ErrorCode.SUPPLIER_INACTIVE, "Supplier is inactive.");
        }
        this.supplier = supplier;
        this.status = PurchaseOrderStatus.DRAFT;
    }

    public Long getId() {
        return id;
    }

    public PurchaseOrderStatus getStatus() {
        return status;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public List<PurchaseOrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public PurchaseOrderItem addItem(Product product, Integer quantity, BigDecimal unitCost) {

        requireDraft();

        boolean containsProduct = items.stream().anyMatch(p -> p.getProduct().equals(product));
        if (containsProduct) {
            throw new BusinessRuleException(ErrorCode.DUPLICATE_ORDER_ITEM, "Product is already in this order.");
        }

        PurchaseOrderItem purchaseOrderItem = new PurchaseOrderItem(product, quantity, unitCost, this);
        items.add(purchaseOrderItem);
        return purchaseOrderItem;
    }

    public BigDecimal getTotal() {
        BigDecimal sum = BigDecimal.ZERO;

        for (PurchaseOrderItem item : this.items) {
            sum = sum.add(item.getSubtotal());
        }

        return sum;
    }

    public void cancel() {
        this.status = changeStatus(PurchaseOrderStatus.CANCELED);
    }

    public void place() {

        PurchaseOrderStatus purchaseOrderStatus = changeStatus(PurchaseOrderStatus.PLACED);

        if (items.isEmpty()) {
            throw new BusinessRuleException(ErrorCode.ORDER_WITHOUT_ITEMS, "Order must have at least one item.");
        }

        this.status = purchaseOrderStatus;
        this.placedAt = Instant.now();
    }

    public void receive() {
        this.status = changeStatus(PurchaseOrderStatus.RECEIVED);
    }

    private PurchaseOrderStatus changeStatus(PurchaseOrderStatus newStatus) {
        if (!this.status.canChangeTo(newStatus)) {
            throw new BusinessRuleException(
                    ErrorCode.INVALID_STATUS_TRANSITION,
                    this.status + " cannot be changed to " + newStatus);
        }
        return newStatus;
    }

    private boolean isDraft() {
        return this.getStatus().equals(PurchaseOrderStatus.DRAFT);
    }

    public void updateItem(Long itemId, Integer quantity, BigDecimal unitCost) {

        requireDraft();

        PurchaseOrderItem item = findItem(itemId);
        item.update(quantity, unitCost);
    }

    public void removeItem(Long itemId) {
        requireDraft();
        PurchaseOrderItem purchaseOrderItem = findItem(itemId);

        items.remove(purchaseOrderItem);
    }

    private PurchaseOrderItem findItem(Long itemId) {

        for (PurchaseOrderItem item : items) {
            if (itemId.equals(item.getId())) {
                return item;
            }
        }
        throw new ResourceNotFoundException(itemId);
    }

    private void requireDraft() {
        if (!isDraft()) {
            throw new BusinessRuleException(ErrorCode.ORDER_NOT_EDITABLE, "Items can only be changed while the order is DRAFT");
        }
    }
}
