package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.product.Product;

import java.math.BigDecimal;

public class PurchaseOrderItem {

    private Long id;
    private PurchaseOrder purchaseOrder;
    private Product product;
    private Integer quantity;
    private BigDecimal unitCost;

    PurchaseOrderItem(Product product, Integer quantity, BigDecimal unitCost, PurchaseOrder purchaseOrder) {

        validate(quantity, unitCost);

        if (!product.isActive()) {
            throw new BusinessRuleException(ErrorCode.PRODUCT_INACTIVE, "Product should be active");
        }

        this.product = product;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.purchaseOrder = purchaseOrder;
    }

    public Long getId() {
        return id;
    }

    public PurchaseOrder getPurchaseOrder() {
        return purchaseOrder;
    }

    public Product getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public BigDecimal getSubtotal() {
        return this.unitCost.multiply(BigDecimal.valueOf(this.quantity));
    }

    void update(Integer quantity, BigDecimal unitCost) {

        validate(quantity, unitCost);

        this.quantity = quantity;
        this.unitCost = unitCost;
    }

    private void validate(Integer quantity, BigDecimal unitCost) {

        if (quantity <= 0) {
            throw new BusinessRuleException(ErrorCode.INVALID_QUANTITY, "Quantity should be greater than zero");
        }
        if (unitCost.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException(ErrorCode.INVALID_UNIT_COST, "Unit cost should be greater than zero");
        }
    }
}
