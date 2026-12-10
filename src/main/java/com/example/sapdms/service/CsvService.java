package com.example.sapdms.service;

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

@Service
public class CsvService {

    public List<SapObject> readSapObjects(Path path) throws IOException {
        List<SapObject> objects = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {

            for (CSVRecord record : parser) {
                SapObject object = new SapObject(
                        record.get("SAP_CODE"),
                        record.get("NAME")
                );

                objects.add(object);
            }
        }
        return objects;
    }

    public List<DmsObject> readDmsObjects(Path path) throws IOException {
        List<DmsObject> objects = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();

        try(Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
            CSVParser parser = format.parse(reader)) {

            for(CSVRecord record : parser) {
                DmsObject object = new DmsObject(
                        record.get("DMS_CODE"),
                        record.get("NAME"),
                        record.get("SAP_REF")
                );

                objects.add(object);
            }
        }
        return objects;
    }

}
