package com.example.sapdms.service;

import com.example.sapdms.dto.DmsCode;
import com.example.sapdms.dto.MappingResponse;
import com.example.sapdms.entity.DmsObject;
import com.example.sapdms.entity.MappingIssue;
import com.example.sapdms.entity.ObjectMapping;
import com.example.sapdms.entity.SapObject;
import com.example.sapdms.exceptions.IncorrectDmsCodeException;
import com.example.sapdms.exceptions.SapNotFoundException;
import com.example.sapdms.model.MappingIssueCode;
import com.example.sapdms.model.Side;
import com.example.sapdms.repository.DmsObjectRepository;
import com.example.sapdms.repository.MappingIssueRepository;
import com.example.sapdms.repository.ObjectMappingRepository;
import com.example.sapdms.repository.SapObjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

@Service
public class MappingService {

    private static final String DMS_OBJECTS_CSV = "dms_objects.csv";
    private static final String SAP_OBJECTS_CSV = "sap_objects.csv";

    private final CsvService csvService;
    private final ObjectMappingRepository objectMappingRepository;
    private final DmsObjectRepository dmsObjectRepository;
    private final MappingIssueRepository mappingIssueRepository;
    private final SapObjectRepository sapObjectRepository;

    public MappingService(
            CsvService csvService,
            ObjectMappingRepository objectMappingRepository,
            DmsObjectRepository dmsObjectRepository,
            MappingIssueRepository mappingIssueRepository,
            SapObjectRepository sapObjectRepository) {
        this.csvService = csvService;
        this.objectMappingRepository = objectMappingRepository;
        this.dmsObjectRepository = dmsObjectRepository;
        this.mappingIssueRepository = mappingIssueRepository;
        this.sapObjectRepository = sapObjectRepository;
    }

    @Transactional(rollbackFor = IOException.class)
    public void importMapping(Path path) throws IOException {
        List<SapObject> sapObjects = csvService.readSapObjects(path.resolve(SAP_OBJECTS_CSV));
        List<DmsObject> dmsObjects = csvService.readDmsObjects(path.resolve(DMS_OBJECTS_CSV));

        objectMappingRepository.deleteAllInBatch();
        mappingIssueRepository.deleteAllInBatch();

        sapObjectRepository.saveAll(sapObjects);
        dmsObjectRepository.saveAll(dmsObjects);

        Set<String> sapCodes = new HashSet<>();
        Map<String, List<DmsObject>> dmsBySapRef = new HashMap<>();
        List<ObjectMapping> mappings = new ArrayList<>();
        List<MappingIssue> issues = new ArrayList<>();

        Set<String> mappedSapCodes = new HashSet<>();

        sapObjects.forEach(sapObject -> sapCodes.add(sapObject.getSapCode()));

        dmsObjects.forEach(dmsObject -> {
            if (dmsObject.getSapRef() == null || dmsObject.getSapRef().isBlank()) {
                issues.add(new MappingIssue(
                        Side.DMS,
                        dmsObject.getDmsCode(),
                        "SAP_REF порожній",
                        MappingIssueCode.DMS_REF_EMPTY
                ));
                return;
            }

            String sapRefNormalized = dmsObject.getSapRef().trim().toUpperCase(Locale.ROOT);

            if (!sapCodes.contains(sapRefNormalized)) {
                issues.add(new MappingIssue(
                        Side.DMS,
                        dmsObject.getDmsCode(),
                        "Такого `SAP_CODE` немає",
                        MappingIssueCode.DMS_REF_NOT_FOUND
                ));
                return;
            }

            dmsBySapRef.computeIfAbsent(sapRefNormalized, k -> new ArrayList<>()).add(dmsObject);
        });

        for (Map.Entry<String, List<DmsObject>> entry : dmsBySapRef.entrySet()) {
            if (entry.getValue().size() > 1) {
                for (DmsObject dmsObject : entry.getValue()) {
                    issues.add(new MappingIssue(
                            Side.DMS,
                            dmsObject.getDmsCode(),
                            "Кілька об'єктів DMS посилаються на одну ТП SAP",
                            MappingIssueCode.DMS_REF_CONFLICT
                    ));
                }
                continue;
            }
            mappings.add(new ObjectMapping(entry.getKey(), entry.getValue().get(0).getDmsCode()));
            mappedSapCodes.add(entry.getKey());
        }

        for (String sapCode : sapCodes) {
            if (!mappedSapCodes.contains(sapCode)) {
                issues.add(new MappingIssue(
                        Side.SAP,
                        sapCode,
                        "ТП SAP після мапінгу лишилася без пари (з будь-якої причини)",
                        MappingIssueCode.SAP_NOT_MAPPED
                ));
            }
        }
        objectMappingRepository.saveAll(mappings);
        mappingIssueRepository.saveAll(issues);
    }

    @Transactional
    public MappingResponse updateOrCreateMapping(String sapCode, DmsCode dmsCode) {

        if (dmsCode.dmsCode() == null || dmsCode.dmsCode().isBlank()) {
            throw new IncorrectDmsCodeException(dmsCode.dmsCode());
        }

        if (!sapObjectRepository.existsById(sapCode)) {
            throw new SapNotFoundException(sapCode);
        }


        ObjectMapping mapping = objectMappingRepository.findById(sapCode)
                .orElseGet(ObjectMapping::new);
        mapping.setSapCode(sapCode);
        mapping.setDmsCode(dmsCode.dmsCode());

        ObjectMapping saved = objectMappingRepository.save(mapping);

        return new MappingResponse(
                saved.getSapCode(),
                saved.getDmsCode()
        );
    }
}
