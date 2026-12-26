package com.ruanlopes.stockflow.purchase.enums;

public enum PurchaseOrderStatus {
    DRAFT,
    PLACED,
    RECEIVED,
    CANCELED;

    public boolean canChangeTo(PurchaseOrderStatus target){
        return switch (this) {
            case DRAFT ->  target == PLACED || target == CANCELED;
            case PLACED -> target == RECEIVED || target == CANCELED;
            case CANCELED, RECEIVED ->  false;
        };
    }
}
