package com.ruanlopes.stockflow.product;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String sku;

    @Column(nullable = false)
    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UnitOfMeasure unit;

    @Column(nullable = false)
    private BigDecimal salePrice;

    @Column(nullable = false)
    private BigDecimal averageCost = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer currentStock = 0;

    @Column(nullable = false)
    private Integer minimumStock;

    @Column(nullable = false)
    private boolean active = true;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    protected Product() {
    }

    public Product(String sku, String name, String description, UnitOfMeasure unitOfMeasure, BigDecimal salePrice, Integer minimumStock, Category category) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.unit = unitOfMeasure;
        this.salePrice = salePrice;
        this.minimumStock = minimumStock;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UnitOfMeasure getUnit() {
        return unit;
    }

    public void setUnit(UnitOfMeasure unit) {
        this.unit = unit;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public BigDecimal getAverageCost() {
        return averageCost;
    }

    public Integer getCurrentStock() {
        return currentStock;
    }

    public Integer getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(Integer minimumStock) {
        this.minimumStock = minimumStock;
    }

    public boolean isActive() {
        return active;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id != null && id.equals(product.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public void deactivate() {
        if (currentStock != 0) {
            throw new BusinessRuleException(ErrorCode.PRODUCT_HAS_STOCK, "Product with stock cannot be deactivated");
        }
        this.active = false;
    }

    public void activate(){
            this.active = true;

    }

    public boolean isLowStock(){
        if (currentStock <= minimumStock && active){
            return true;
        }
        else{
            return false;
        }
    }

    public void increaseStock(int quantity, BigDecimal unitCost) {
        if (quantity <= 0){
            throw new BusinessRuleException(ErrorCode.INVALID_QUANTITY, "Quantity must be greater than zero");
        }
        if (!this.active){
            throw new BusinessRuleException(ErrorCode.PRODUCT_INACTIVE, "Product is inactive");
        }

        BigDecimal oldStockValue = this.averageCost.multiply(
                BigDecimal.valueOf(this.currentStock)
        );

        BigDecimal incomingStockValue = unitCost.multiply(
                BigDecimal.valueOf(quantity)
        );

        int newStock = this.currentStock + quantity;

        BigDecimal total = oldStockValue.add(incomingStockValue);

        this.averageCost = total.divide(
                BigDecimal.valueOf(newStock),
                4,
                RoundingMode.HALF_EVEN
        );

        this.currentStock = newStock;
    }

    public void decreaseStock(int quantity) {

        if (!this.active){
            throw new BusinessRuleException(ErrorCode.PRODUCT_INACTIVE, "Product is inactive");
        }

        if(quantity <= 0){
            throw new BusinessRuleException(ErrorCode.INVALID_QUANTITY, "Quantity must be greater than zero");
        }

        if (quantity > this.currentStock) {
            throw new BusinessRuleException(ErrorCode.INSUFFICIENT_STOCK, "Balance stock insufficient to decrease inventory");
        }

        this.currentStock -= quantity;
    }

    public void revertTo(int balance, BigDecimal averageCost){
        if (!this.isActive()){
            throw new BusinessRuleException(ErrorCode.PRODUCT_INACTIVE, "Product is inactive" );
        }
        this.currentStock = balance;
        this.averageCost = averageCost;
    }

}
