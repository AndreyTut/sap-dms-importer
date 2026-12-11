package com.example.sapdms.dto;

public record OutageCsvRecord(
        long recordNo,
        String outageId,
        String techPlace,
        String outageType,
        String status,
        String reasonCode,
        String startTs,
        String endTs,
        String customers,
        String comment,
        String changedAt
) {
}
