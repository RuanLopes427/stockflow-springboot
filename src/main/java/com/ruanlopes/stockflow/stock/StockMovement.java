package com.ruanlopes.stockflow.stock;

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
}
