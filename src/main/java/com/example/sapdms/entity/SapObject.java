package com.example.sapdms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class SapObject {
    @Id
    @Column(length = 30)
    private String sapCode;

    @Column(length = 100)
    private String name;

    public SapObject() {
    }

    public SapObject(String sapCode, String name) {
        this.sapCode = sapCode;
        this.name = name;
    }

    public void setSapCode(String sapCode) {
        this.sapCode = sapCode;
    }

    public String getSapCode() {
        return sapCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
