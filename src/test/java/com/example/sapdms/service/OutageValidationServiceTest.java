package com.example.sapdms.service;

import com.example.sapdms.dto.OutageCsvRecord;
import com.example.sapdms.dto.ValidatedOutage;
import com.example.sapdms.model.CodeDictionary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OutageValidationServiceTest {

    private final CodeDictionary dictionary = new CodeDictionary(
            Map.of(
                    "OUTAGE_TYPE", Map.of("1", "EMERGENCY"),
                    "STATUS", Map.of("DONE", "CLOSED"),
                    "REASON", Map.of("R1", "REPAIR")
            )
    );

    private final Map<String, String> objectMappings = Map.of(
            "AX-12-TS0910", "KT.1282.13"
    );

    private OutageValidationService subject = new OutageValidationService(
            new OutageDateParser()
    );

    @Test
    @DisplayName("validate happy path")
    void validate() {
        //given
        OutageCsvRecord record = new OutageCsvRecord(
                42L,
                "100500",
                "AX-12-TS0910",
                "1",
                "DONE",
                "R1",
                "08.11.2026 00:25:00",
                "08.11.2026 07:40:00",
                "42",
                "some comment",
                "09.11.2026 05:48:00"
        );
        //when
        ValidatedOutage validated = subject.validate(record, dictionary, objectMappings);
        //then
        assertNotNull(validated);
        assertEquals("100500", validated.sapOutageId());
        assertEquals("KT.1282.13", validated.dmsCode());
        assertEquals("EMERGENCY", validated.outageType());
        assertEquals("CLOSED", validated.status());
        assertEquals("REPAIR", validated.reasonCode());
        assertEquals(Instant.parse("2026-11-07T22:25:00Z"), validated.startTime());
        assertEquals(Instant.parse("2026-11-08T05:40:00Z"), validated.endTime());
        assertEquals(42, validated.customers());
        assertEquals("some comment", validated.comment());
        assertEquals(Instant.parse("2026-11-09T03:48:00Z"), validated.changedAt());
        assertEquals("AX-12-TS0910", validated.techPlace());
    }
}
