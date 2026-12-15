package com.ruanlopes.stockflow.stock.enums;

import java.util.Set;

public enum MovementReason {

    PURCHASE_RECEIPT(Set.of(MovementType.IN), false),
    CUSTOMER_RETURN(Set.of(MovementType.IN), true),
    SALE(Set.of(MovementType.OUT), true),
    LOSS(Set.of(MovementType.OUT), true),
    INTERNAL_USE(Set.of(MovementType.OUT), true),
    INVENTORY_ADJUSTMENT(Set.of(MovementType.OUT, MovementType.IN), false),
    REVERSAL(Set.of(MovementType.OUT, MovementType.IN), false);

    private final Set<MovementType> allowedTypes;
    private final boolean isManual;

    MovementReason(Set<MovementType> movementTypes, boolean manual) {
        this.allowedTypes = movementTypes;
        this.isManual = manual;
    }

    public boolean allows(MovementType type) {
        return allowedTypes.contains(type);
    }

    public boolean isManual() {
        return this.isManual;
    }
}


