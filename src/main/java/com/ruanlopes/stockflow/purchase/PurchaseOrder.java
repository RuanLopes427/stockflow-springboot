package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.purchase.enums.PurchaseOrderStatus;
import com.ruanlopes.stockflow.supplier.Supplier;

import java.time.Instant;

public class PurchaseOrder {

    private Long id;
    private PurchaseOrderStatus status;
    private Supplier supplier;
    private Instant createdAt;
    private Instant placedAt;
    private Instant receivedAt;

    public PurchaseOrder(Supplier supplier){
        if (!supplier.isActive()){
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

    public void cancel(){
        this.status = changeStatus(PurchaseOrderStatus.CANCELED);
    }

    public void place(){
        this.status = changeStatus(PurchaseOrderStatus.PLACED);
    }

    public void receive(){
        this.status = changeStatus(PurchaseOrderStatus.RECEIVED);
    }

    private PurchaseOrderStatus changeStatus(PurchaseOrderStatus newStatus){
        if(!this.status.canChangeTo(newStatus)){
            throw new BusinessRuleException(
                    ErrorCode.INVALID_STATUS_TRANSITION,
                    this.status + " cannot be changed to " + newStatus);
        }
        return newStatus;

    }
}
