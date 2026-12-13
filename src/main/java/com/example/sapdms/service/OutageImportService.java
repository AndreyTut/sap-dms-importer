package com.example.sapdms.service;

import com.example.sapdms.dto.OutageCsvRecord;
import com.example.sapdms.dto.ValidatedOutage;
import com.example.sapdms.entity.ImportIssue;
import com.example.sapdms.entity.ImportRun;
import com.example.sapdms.entity.ObjectMapping;
import com.example.sapdms.exceptions.OutageValidationException;
import com.example.sapdms.model.CodeDictionary;
import com.example.sapdms.repository.ImportIssueRepository;
import com.example.sapdms.repository.ImportRunRepository;
import com.example.sapdms.repository.ObjectMappingRepository;
import com.example.sapdms.repository.OutageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OutageImportService {

    private final ImportRunRepository importRunRepository;
    private final OutageDeduplicationService outageDeduplicationService;
    private final OutageValidationService outageValidationService;
    private final CsvService csvService;
    private final CodeMappingService codeMappingService;
    private final ObjectMappingRepository objectMappingRepository;
    private final OutageRepository outageRepository;
    private final ImportIssueRepository importIssueRepository;


    public OutageImportService(
            ImportRunRepository importRunRepository,
            OutageDeduplicationService outageDeduplicationService,
            OutageValidationService outageValidationService,
            CsvService csvService,
            CodeMappingService codeMappingService,
            ObjectMappingRepository objectMappingRepository,
            OutageRepository outageRepository,
            ImportIssueRepository importIssueRepository) {
        this.importRunRepository = importRunRepository;
        this.outageDeduplicationService = outageDeduplicationService;
        this.outageValidationService = outageValidationService;
        this.csvService = csvService;
        this.codeMappingService = codeMappingService;
        this.objectMappingRepository = objectMappingRepository;
        this.outageRepository = outageRepository;
        this.importIssueRepository = importIssueRepository;
    }

    @Transactional(rollbackFor = IOException.class)
    public void importOutages(Path path) throws IOException {

        ImportRun newImportRun = new ImportRun();
        newImportRun.setFileName(path.getFileName().toString());
        newImportRun.setStartedAt(Instant.now());
        ImportRun importRun = importRunRepository.save(newImportRun);

        List<OutageCsvRecord> records = csvService.readOutages(path);
        List<OutageCsvRecord> deduplicated = outageDeduplicationService.deduplicate(records);

        CodeDictionary dictionary = codeMappingService.loadMappings(path.resolveSibling("map_codes.csv"));

        Map<String, String> sapToDmsCodeMap = objectMappingRepository.findAll().stream()
                .collect(Collectors.toMap(ObjectMapping::getSapCode, ObjectMapping::getDmsCode));

        for (OutageCsvRecord record : deduplicated) {
            try {
                ValidatedOutage validated = outageValidationService.validate(
                        record, dictionary, sapToDmsCodeMap
                );

                outageRepository.upsert(
                        validated.sapOutageId(),
                        validated.dmsCode(),
                        validated.techPlace(),
                        validated.outageType(),
                        validated.status(),
                        validated.reasonCode(),
                        validated.startTime(),
                        validated.endTime(),
                        validated.customers(),
                        validated.comment(),
                        validated.changedAt()
                );

            } catch (OutageValidationException e) {

                ImportIssue issue = new ImportIssue();
                issue.setImportRun(importRun);
                issue.setCode(e.getIssueCode());
                issue.setMessage(e.getMessage());
                issue.setSapOutageId(record.outageId());
                issue.setRecordNo(Math.toIntExact(record.recordNo()));
                importIssueRepository.save(issue);
            }
        }

        importRun.setFinishedAt(Instant.now());

    }
}
