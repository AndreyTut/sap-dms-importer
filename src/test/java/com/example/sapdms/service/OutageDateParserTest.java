package com.example.sapdms.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class OutageDateParserTest {

    private final OutageDateParser subject = new OutageDateParser();

    @ParameterizedTest(name = "parse() should correctly parse {0} to {1}")
    @DisplayName("parse() happy path")
    @MethodSource("getTestDates")
    void parse_WhenDateIsCorrect_ShouldReturnCorrectInstant(String value, String expected) {
        //when
        Instant result = subject.parse(value);
        //then
        assertEquals(Instant.parse(expected), result);
    }

    @ParameterizedTest(name = "parseNullable() should correctly parse {0} to {1}")
    @DisplayName("parseNullable() happy path")
    @MethodSource("getTestDates")
    void parseNullable_WhenDateIsCorrect_ShouldReturnCorrectInstant(String value, String expected) {
        //when
        Instant result = subject.parseNullable(value);
        //then
        assertEquals(Instant.parse(expected), result);
    }

    @ParameterizedTest(name = "parse() when date is {0} should throw DateTimeParseException")
    @DisplayName("parse() bad dates")
    @ValueSource(strings = {
            "30.02.2026 15:30:00",
            "12.12.2026 25:00:00"
    })
    void parse_WhenDateIsIncorrect_ShouldThrowException(String value) {
        Assertions.assertThrows(DateTimeParseException.class, () -> subject.parse(value));
    }

    @ParameterizedTest(name = "parseNullable() should return null when input is {0}")
    @DisplayName("parseNullable() happy path")
    @NullAndEmptySource
    @ValueSource(strings = {
            "00.00.0000 00:00:00"
    })
    void parseNullable(String value) {
        //when
        Instant result = subject.parseNullable(value);
        //then
        assertNull(result);
    }

    private static Stream<Arguments> getTestDates() {
        return Stream.of(
                Arguments.of("12.12.2026 15:30:00", "2026-12-12T13:30:00Z"),
                Arguments.of("12.07.2026 15:30:00", "2026-07-12T12:30:00Z"),
                Arguments.of("12.12.2026 24:00:00", "2026-12-12T21:59:59Z"),
                Arguments.of("12.12.2026 00:00:00", "2026-12-11T22:00:00Z")
        );
    }
}
