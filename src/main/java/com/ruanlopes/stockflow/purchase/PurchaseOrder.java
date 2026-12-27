package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.purchase.enums.PurchaseOrderStatus;
import com.ruanlopes.stockflow.supplier.Supplier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PurchaseOrder {

    private Long id;
    private PurchaseOrderStatus status;
    private Supplier supplier;
    private Instant createdAt;
    private Instant placedAt;
    private Instant receivedAt;
    private List<PurchaseOrderItem> items = new ArrayList<>();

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

    public void addItem(Product product, Integer quantity, BigDecimal unitCost) {

        if(!isDraft()){
            throw new BusinessRuleException(ErrorCode.ORDER_NOT_EDITABLE, "For add item the status should be DRAFT");
        }

        boolean containsProduct = items.stream().anyMatch(p -> p.getProduct().equals(product));
            if (containsProduct){
                throw new BusinessRuleException(ErrorCode.DUPLICATE_ORDER_ITEM, "Product is already in this order.");
            }

        PurchaseOrderItem purchaseOrderItem = new PurchaseOrderItem(product, quantity, unitCost, this);
        items.add(purchaseOrderItem);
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

    private boolean isDraft(){
        return this.getStatus().equals(PurchaseOrderStatus.DRAFT);
    }
}
