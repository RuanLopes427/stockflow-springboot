package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private MovementType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private MovementReason reason;

    @Column(nullable = false, updatable = false)
    private Integer quantity;

    @Column(nullable = false, updatable = false)
    private BigDecimal unitCost;

    @Column(nullable = false, updatable = false)
    private Integer balanceAfter;

    @Column(nullable = false, updatable = false)
    private BigDecimal averageCostAfter;

    @Column(nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(updatable = false)
    private String note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversed_movement_id", updatable = false)
    private StockMovement reversedMovement;

    @PrePersist
    void onOccurred(){
        occurredAt = Instant.now();
    }

    protected StockMovement(){
    }

    public StockMovement(MovementType type, MovementReason reason, Integer quantity, BigDecimal unitCost, String note, Product product) {
        this.type = type;
        this.reason = reason;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.note = note;
        this.product = product;
        this.averageCostAfter = product.getAverageCost();
        this.balanceAfter = product.getCurrentStock();
    }

    public Long getId() {
        return id;
    }

    public MovementType getType() {
        return type;
    }

    public MovementReason getReason() {
        return reason;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public Integer getBalanceAfter() {
        return balanceAfter;
    }

    public BigDecimal getAverageCostAfter() {
        return averageCostAfter;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getNote() {
        return note;
    }

    public Product getProduct() {
        return product;
    }

    public StockMovement getReversedMovement() {
        return reversedMovement;
    }

    public StockMovement reverse(int previousBalance, BigDecimal previousAverageCost){

        if (this.reason.equals(MovementReason.REVERSAL) || this.reason.equals(MovementReason.PURCHASE_RECEIPT)){
            throw new BusinessRuleException(ErrorCode.MOVEMENT_NOT_REVERSIBLE, "Cannot be reversed");
        }

        if (previousBalance < 0){
            throw new BusinessRuleException(ErrorCode.INVALID_QUANTITY, "Balance cannot be negative");
        }
        if (previousAverageCost.compareTo(BigDecimal.ZERO) < 0){
            throw new BusinessRuleException(ErrorCode.INVALID_QUANTITY, "Average cost cannot be negative");
        }

        this.product.revertTo(previousBalance, previousAverageCost);

        StockMovement stockMovement = new StockMovement(type.opposite(), MovementReason.REVERSAL, quantity, unitCost, "Reversal of movement " + id, product);
        stockMovement.reversedMovement = this;

        return stockMovement;

    }

}
