package com.example.sapdms.exceptions;

import com.example.sapdms.model.ImportIssueCode;

public class OutageValidationException extends RuntimeException {
    private final ImportIssueCode issueCode;

    public OutageValidationException(ImportIssueCode issueCode, String message) {
        super(message);
        this.issueCode = issueCode;
    }

    public ImportIssueCode getIssueCode() {
        return issueCode;
    }
}
