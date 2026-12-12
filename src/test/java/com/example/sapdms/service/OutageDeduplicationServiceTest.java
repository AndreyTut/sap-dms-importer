package com.example.sapdms.service;

import com.example.sapdms.dto.OutageCsvRecord;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

class OutageDeduplicationServiceTest {

    public static final String DATE = "12.12.2026 10:00:00";
    public static final String DATE_1 = "14.12.2026 10:00:00";
    private final OutageDeduplicationService subject = new OutageDeduplicationService(new OutageDateParser());

    @Test
    @DisplayName("When no duplicates should return same list")
    void deduplicate_WhenNoDuplicates_ShouldReturnSameList() {
        //given
        List<OutageCsvRecord> records = List.of(
                getStub("1", DATE),
                getStub("2", DATE)
        );
        //when
        List<OutageCsvRecord> result = subject.deduplicate(records);
        //then
        Assertions.assertThat(result).containsExactlyInAnyOrder(getStub("1", DATE), getStub("2", DATE));
    }

    @Test
    @DisplayName("When id duplicate should return with one fresher")
    void deduplicate_WhenDuplicates_ShouldReturnListWithoutDuplicates() {
        //given
        List<OutageCsvRecord> records = List.of(
                getStub("42", DATE),
                getStub("42", DATE_1)
        );
        //when
        List<OutageCsvRecord> result = subject.deduplicate(records);
        //then
        Assertions.assertThat(result.size()).isEqualTo(1);
        Assertions.assertThat(result.get(0).outageId()).isEqualTo("42");
        Assertions.assertThat(result.get(0).changedAt()).isEqualTo(DATE_1);
    }

    @Test
    @DisplayName("When id duplicate and date duplicate should return with one of them")
    void deduplicate_WhenDuplicatesIdAndDate_ShouldReturnListWithoutDuplicates() {
        //given
        List<OutageCsvRecord> records = List.of(
                getStub("42", DATE),
                getStub("42", DATE)
        );
        //when
        List<OutageCsvRecord> result = subject.deduplicate(records);
        //then
        Assertions.assertThat(result.size()).isEqualTo(1);
        Assertions.assertThat(result.get(0).outageId()).isEqualTo("42");
        Assertions.assertThat(result.get(0).changedAt()).isEqualTo(DATE);
    }

    @Test
    @DisplayName("When id duplicate and date duplicate should return with one of them")
    void deduplicate_WhenEmptyListGiven_ShouldReturnEmptyList() {
        //given
        List<OutageCsvRecord> records = List.of();
        //when
        List<OutageCsvRecord> result = subject.deduplicate(records);
        //then
        Assertions.assertThat(result).isEmpty();
    }

    private OutageCsvRecord getStub(String id, String date) {
        return new OutageCsvRecord(
                42L,
                id,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                date
        );
    }
}
