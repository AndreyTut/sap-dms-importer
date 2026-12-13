package com.example.sapdms.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
public class Outage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String sapOutageId;

    @Column(length = 30, nullable = false)
    private String dmsCode;

    @Column(length = 60, nullable = false)
    private String sourceTechPlace;

    @Column(length = 20, nullable = false)
    private String outageType;

    @Column(length = 20, nullable = false)
    private String status;

    @Column(length = 30)
    private String reasonCode;

    @Column(nullable = false)
    private Instant startTime;
    private Instant endTime;

    @Column(nullable = false)
    private Instant sourceChangedAt;
    private Integer customers;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;


    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getSapOutageId() {
        return sapOutageId;
    }

    public void setSapOutageId(String sapOutageId) {
        this.sapOutageId = sapOutageId;
    }

    public String getDmsCode() {
        return dmsCode;
    }

    public void setDmsCode(String dmsCode) {
        this.dmsCode = dmsCode;
    }

    public String getSourceTechPlace() {
        return sourceTechPlace;
    }

    public void setSourceTechPlace(String sourceTechPlace) {
        this.sourceTechPlace = sourceTechPlace;
    }

    public String getOutageType() {
        return outageType;
    }

    public void setOutageType(String outageType) {
        this.outageType = outageType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public Instant getSourceChangedAt() {
        return sourceChangedAt;
    }

    public void setSourceChangedAt(Instant changedAt) {
        this.sourceChangedAt = changedAt;
    }

    public Integer getCustomers() {
        return customers;
    }

    public void setCustomers(Integer customers) {
        this.customers = customers;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
