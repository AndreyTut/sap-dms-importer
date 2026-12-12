package com.example.sapdms.dto;

public record CodeMappingCsvRecord(
        String dictionary,
        String sourceCode,
        String targetCode,
        String description
) {
}
