package com.example.sapdms.service;

import com.example.sapdms.dto.CodeMappingCsvRecord;
import com.example.sapdms.dto.OutageCsvRecord;
import com.example.sapdms.entity.DmsObject;
import com.example.sapdms.entity.SapObject;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Service
public class CsvService {

    public List<SapObject> readSapObjects(Path path) throws IOException {
        return readCsv(path, record -> new SapObject(
                        record.get("SAP_CODE"),
                        record.get("NAME")
                )
        );
    }

    public List<DmsObject> readDmsObjects(Path path) throws IOException {
        return readCsv(path, record -> new DmsObject(
                        record.get("DMS_CODE"),
                        record.get("NAME"),
                        record.get("SAP_REF")
                )
        );
    }

    public List<OutageCsvRecord> readOutages(Path path) throws IOException {
        return readCsv(path, record -> new OutageCsvRecord(
                        record.getRecordNumber(),
                        record.get("OUTAGE_ID"),
                        record.get("TECH_PLACE"),
                        record.get("OUTAGE_TYPE"),
                        record.get("STATUS"),
                        record.get("REASON_CODE"),
                        record.get("START_TS"),
                        record.get("END_TS"),
                        record.get("CUSTOMERS"),
                        record.get("COMMENT"),
                        record.get("CHANGED_AT")
                )
        );
    }

    public List<CodeMappingCsvRecord> readCodeMappings(Path path) throws IOException {
        return readCsv(path, record -> new CodeMappingCsvRecord(
                        record.get("DICTIONARY"),
                        record.get("SOURCE_CODE"),
                        record.get("TARGET_CODE"),
                        record.get("DESCRIPTION")
                )
        );
    }

    private <T> List<T> readCsv(Path path, Function<CSVRecord, T> mapper) throws IOException {

        List<T> objects = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {
            for (CSVRecord record : parser) {
                objects.add(mapper.apply(record));
            }

        }
        return objects;
    }
}
