package com.example.sapdms.exceptions;

public class IncorrectDmsCodeException extends RuntimeException {

    public IncorrectDmsCodeException(String dmsCode) {
        super(String.format("Некоректне значення dms %s", dmsCode));
    }
}
