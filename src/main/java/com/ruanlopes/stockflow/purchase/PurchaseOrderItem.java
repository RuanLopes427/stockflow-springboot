package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.product.Product;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_order_items")
public class PurchaseOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch =  FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private BigDecimal unitCost;

    protected PurchaseOrderItem(){}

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
