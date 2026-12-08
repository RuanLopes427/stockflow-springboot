package com.ruanlopes.stockflow.common.exception;

public class BusinessRuleException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessRuleException(ErrorCode code, String message) {
        super(message);
        this.errorCode = code;
    }

    public ErrorCode getCode(){
        return this.errorCode;
    }
}
