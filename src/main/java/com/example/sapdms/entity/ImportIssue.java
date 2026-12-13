package com.example.sapdms.entity;

import com.example.sapdms.model.ImportIssueCode;
import jakarta.persistence.*;

@Entity
public class ImportIssue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "run_id", nullable = false)
    private ImportRun importRun;

    private Integer recordNo;

    @Column(length = 20)
    private String sapOutageId;

    @Enumerated(EnumType.STRING)
    @Column(length = 40, nullable = false)
    private ImportIssueCode code;

    @Column(columnDefinition = "TEXT")
    private String message;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public ImportRun getImportRun() {
        return importRun;
    }

    public void setImportRun(ImportRun importRun) {
        this.importRun = importRun;
    }

    public Integer getRecordNo() {
        return recordNo;
    }

    public void setRecordNo(Integer recordNo) {
        this.recordNo = recordNo;
    }

    public String getSapOutageId() {
        return sapOutageId;
    }

    public void setSapOutageId(String sapOutageId) {
        this.sapOutageId = sapOutageId;
    }

    public ImportIssueCode getCode() {
        return code;
    }

    public void setCode(ImportIssueCode code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
