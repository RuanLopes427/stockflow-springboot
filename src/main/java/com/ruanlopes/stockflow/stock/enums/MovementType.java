package com.ruanlopes.stockflow.stock.enums;

public enum MovementType {
    IN,
    OUT;

    public MovementType opposite(){
        if(this == IN){
            return MovementType.OUT;
        }
        else {
            return MovementType.IN;
        }
    }
}
