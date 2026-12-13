package com.example.sapdms.exceptions;

public class SapNotFoundException extends RuntimeException {

    public SapNotFoundException(String sapCode) {
        super(String.format("Не існує ТП з кодом %s", sapCode));
    }
}
