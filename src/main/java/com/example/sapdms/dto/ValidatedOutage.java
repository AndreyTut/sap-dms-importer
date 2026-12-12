package com.example.sapdms.dto;

import java.time.Instant;

public record ValidatedOutage(
        String sapOutageId,
        String dmsCode,
        String techPlace,
        String outageType,
        String status,
        String reasonCode,
        Instant startTime,
        Instant endTime,
        Integer customers,
        String comment,
        Instant changedAt
) {
}
