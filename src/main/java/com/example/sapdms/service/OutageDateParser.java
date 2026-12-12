package com.example.sapdms.service;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

@Component
public class OutageDateParser {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm:ss")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final ZoneId ZONE_ID =
            ZoneId.of("Europe/Kyiv");

    public Instant parse(String value) {
        if (value.endsWith("24:00:00")) {
            value = value.replace("24:00:00", "23:59:59");
        }
        LocalDateTime ldt = LocalDateTime.parse(value, FORMATTER);
        return ldt.atZone(ZONE_ID).toInstant();
    }

    public Instant parseNullable(String value) {
        if (value == null || value.isEmpty() || value.equals("00.00.0000 00:00:00")) {
            return null;
        }
        return parse(value);
    }
}
