package com.example.sapdms.dto;

import java.time.Instant;
import java.time.OffsetDateTime;

public record OutageResponse(

        String sapOutageId,
        String dmsCode,
        String techPlace,
        String type,
        String status,
        String reason,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        Integer customers,
        String comment,
        OffsetDateTime changedAt
) {
}
