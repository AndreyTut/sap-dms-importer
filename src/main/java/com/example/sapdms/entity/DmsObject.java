package com.example.sapdms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class DmsObject {

    @Id
    @Column(length = 30)
    private String dmsCode;

    @Column(length = 100)
    private String name;

    @Column(length = 60)
    private String sapRef;

    public DmsObject() {
    }

    public DmsObject(String dmsCode, String name, String sapRef) {
        this.dmsCode = dmsCode;
        this.name = name;
        this.sapRef = sapRef;
    }

    public String getDmsCode() {
        return dmsCode;
    }

    public void setDmsCode(String dmsCode) {
        this.dmsCode = dmsCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSapRef() {
        return sapRef;
    }

    public void setSapRef(String sapRef) {
        this.sapRef = sapRef;
    }
}
