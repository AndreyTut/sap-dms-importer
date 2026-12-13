package com.example.sapdms.exceptions;

public class OutageNotFoundException extends RuntimeException {

    public OutageNotFoundException(String id) {
        super(String.format("Відключення %s не знайдено", id));
    }
}
