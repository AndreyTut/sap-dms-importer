package com.example.sapdms.entity;

import com.example.sapdms.model.MappingIssueCode;
import com.example.sapdms.model.Side;
import jakarta.persistence.*;

@Entity
public class MappingIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 3, nullable = false)
    @Enumerated(EnumType.STRING)
    private Side side;

    @Column(length = 30, nullable = false)
    private String objectCode;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "code", length = 40, nullable = false)
    @Enumerated(EnumType.STRING)
    private MappingIssueCode mappingIssueCode;

    public MappingIssue() {
    }

    public MappingIssue(Side side, String objectCode, String message, MappingIssueCode mappingIssueCode) {
        this.side = side;
        this.objectCode = objectCode;
        this.message = message;
        this.mappingIssueCode = mappingIssueCode;
    }

    public Long getId() {
        return id;
    }

    public Side getSide() {
        return side;
    }

    public void setSide(Side side) {
        this.side = side;
    }

    public String getObjectCode() {
        return objectCode;
    }

    public void setObjectCode(String objectCode) {
        this.objectCode = objectCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public MappingIssueCode getCode() {
        return mappingIssueCode;
    }

    public void setCode(MappingIssueCode mappingIssueCode) {
        this.mappingIssueCode = mappingIssueCode;
    }
}
