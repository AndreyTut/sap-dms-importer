package com.example.sapdms.service;

import com.example.sapdms.dto.CodeMappingCsvRecord;
import com.example.sapdms.model.CodeDictionary;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CodeMappingService {

    private final CsvService csvService;

    public CodeMappingService(CsvService csvService) {
        this.csvService = csvService;
    }

    public CodeDictionary loadMappings(Path path) throws IOException {
        List<CodeMappingCsvRecord> codeMappingCsvRecords = csvService.readCodeMappings(path);
        Map<String, Map<String, String>> result = new HashMap<>();

        for (CodeMappingCsvRecord record : codeMappingCsvRecords) {
            result.computeIfAbsent(record.dictionary().trim().toUpperCase(Locale.ROOT),
                    k -> new HashMap<>()).put(record.sourceCode().trim().toUpperCase(Locale.ROOT), record.targetCode());
        }
        return new CodeDictionary(result);
    }
}
