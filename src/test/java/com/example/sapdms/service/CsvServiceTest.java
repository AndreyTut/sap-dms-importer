package com.example.sapdms.service;

import com.example.sapdms.entity.DmsObject;
import com.example.sapdms.entity.SapObject;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

class CsvServiceTest {

    private final CsvService subject = new CsvService();
    private final Path pathToSap = Path.of("src/test/resources/static/sap_objects.csv");
    private final Path pathToDms = Path.of("src/test/resources/static/dms_objects.csv");

    @Test
    @DisplayName("When correct sap_objects.csv provided should return correct List")
    void readSapObjects() throws IOException {
        //given
        int expectedSize = 80;
        String expectedSapCode = "AX-12-TS0910";
        String expectedName = "ТП-910";
        //when
        List<SapObject> objects = subject.readSapObjects(pathToSap);
        //then
        Assertions.assertThat(objects).hasSize(expectedSize);
        Assertions.assertThat(objects.get(0).getSapCode()).isEqualTo(expectedSapCode);
        Assertions.assertThat(objects.get(0).getName()).isEqualTo(expectedName);
    }

    @Test
    @DisplayName("When correct sap_objects.csv provided should return correct List")
    void readDmsObjects() throws IOException {
        //given
        int expectedSize = 80;
        String expectedDmsCode = "KT.1282.13";
        String expectedDmsName = "КТП-1282";
        String expectedSapRef = " AX-13-TS0295 ";
        //when
        List<DmsObject> dmsObjects = subject.readDmsObjects(pathToDms);
        //then
        Assertions.assertThat(dmsObjects).hasSize(expectedSize);
        Assertions.assertThat(dmsObjects.get(0).getDmsCode()).isEqualTo(expectedDmsCode);
        Assertions.assertThat(dmsObjects.get(0).getName()).isEqualTo(expectedDmsName);
        Assertions.assertThat(dmsObjects.get(0).getSapRef()).isEqualTo(expectedSapRef);
    }
}
