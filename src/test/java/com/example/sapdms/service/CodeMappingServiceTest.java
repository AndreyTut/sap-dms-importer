package com.example.sapdms.service;

import com.example.sapdms.dto.CodeMappingCsvRecord;
import com.example.sapdms.model.CodeDictionary;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CodeMappingServiceTest {

    @Mock
    private CsvService csvService;

    @InjectMocks
    private CodeMappingService subject;

    @Test
    @DisplayName("loadMappings happy path")
    void loadMappings() throws IOException {
        //when
        Mockito.when(csvService.readCodeMappings(Mockito.any())).thenReturn(List.of(
                new CodeMappingCsvRecord("OUTAGE_TYPE", "1", "EMERGENCY", "Аварійне відключення"),
                new CodeMappingCsvRecord("OUTAGE_TYPE", "2", "PLANNED", "Планове відключення"),
                new CodeMappingCsvRecord("STATUS", "DONE", "CLOSED", "Завершено")
        ));

        CodeDictionary codeDictionary = subject.loadMappings(Path.of("path"));

        Assertions.assertEquals("EMERGENCY", codeDictionary.resolve("OUTAGE_TYPE", "1"));
        Assertions.assertEquals("PLANNED", codeDictionary.resolve("OUTAGE_TYPE", "2"));
        Assertions.assertEquals("CLOSED", codeDictionary.resolve("STATUS", "DONE"));
        Assertions.assertEquals("CLOSED", codeDictionary.resolve(" status ", " done "));
        Assertions.assertNull(codeDictionary.resolve("STATUS", "UNKNOWN"));
        Assertions.assertNull(codeDictionary.resolve("UNKNOWN", "DONE"));
    }
}
