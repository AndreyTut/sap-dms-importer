package com.example.sapdms.service;

import com.example.sapdms.entity.DmsObject;
import com.example.sapdms.entity.MappingIssue;
import com.example.sapdms.entity.ObjectMapping;
import com.example.sapdms.entity.SapObject;
import com.example.sapdms.model.MappingIssueCode;
import com.example.sapdms.model.Side;
import com.example.sapdms.repository.DmsObjectRepository;
import com.example.sapdms.repository.MappingIssueRepository;
import com.example.sapdms.repository.ObjectMappingRepository;
import com.example.sapdms.repository.SapObjectRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.tuple;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class MappingServiceTest {

    private static final String DMS_OBJECTS_CSV = "dms_objects.csv";
    private static final String SAP_OBJECTS_CSV = "sap_objects.csv";

    private static final Path PATH = Path.of("some/path");

    @Mock
    private CsvService csvService;
    @Mock
    private ObjectMappingRepository objectMappingRepository;
    @Mock
    private DmsObjectRepository dmsObjectRepository;
    @Mock
    private MappingIssueRepository mappingIssueRepository;
    @Mock
    private SapObjectRepository sapObjectRepository;

    @InjectMocks
    private MappingService subject;

    @Captor
    private ArgumentCaptor<Path> pathArgumentCaptor;
    @Captor
    private ArgumentCaptor<List<DmsObject>> dmsObjectsArgumentCaptor;
    @Captor
    private ArgumentCaptor<List<SapObject>> sapObjectsArgumentCaptor;
    @Captor
    private ArgumentCaptor<List<ObjectMapping>> mappingsArgumentCaptor;
    @Captor
    private ArgumentCaptor<List<MappingIssue>> issuesArgumentCaptor;

    @Test
    @DisplayName("importMapping happy path")
    void shouldCreateMappingForValidSapRef() throws IOException {
        //given
        SapObject sapObject = new SapObject("AX-12-TS0910", "Test sap");
        DmsObject dmsObject = new DmsObject("KT.1282.13", "Test dms", " ax-12-ts0910 ");

        Mockito.when(csvService.readSapObjects(any())).thenReturn(List.of(sapObject));
        Mockito.when(csvService.readDmsObjects(any())).thenReturn(List.of(dmsObject));

        //when
        subject.importMapping(PATH);

        //then
        Mockito.verify(csvService).readSapObjects(pathArgumentCaptor.capture());
        Mockito.verify(csvService).readDmsObjects(pathArgumentCaptor.capture());

        Mockito.verify(objectMappingRepository).deleteAllInBatch();
        Mockito.verify(mappingIssueRepository).deleteAllInBatch();

        Mockito.verify(sapObjectRepository).saveAll(sapObjectsArgumentCaptor.capture());
        Mockito.verify(dmsObjectRepository).saveAll(dmsObjectsArgumentCaptor.capture());

        assertEquals(PATH.resolve(SAP_OBJECTS_CSV), pathArgumentCaptor.getAllValues().get(0));
        assertEquals(PATH.resolve(DMS_OBJECTS_CSV), pathArgumentCaptor.getAllValues().get(1));

        assertEquals(List.of(sapObject), sapObjectsArgumentCaptor.getAllValues().get(0));
        assertEquals(List.of(dmsObject), dmsObjectsArgumentCaptor.getAllValues().get(0));

        Mockito.verify(objectMappingRepository).saveAll(mappingsArgumentCaptor.capture());

        List<ObjectMapping> mappings = mappingsArgumentCaptor.getValue();

        assertEquals(1, mappings.size());
        assertEquals("AX-12-TS0910", mappings.get(0).getSapCode());
        assertEquals("KT.1282.13", mappings.get(0).getDmsCode());

        Mockito.verify(mappingIssueRepository).saveAll(List.of());
    }

    @Test
    @DisplayName("importMapping with invalid and conflicting SAP references")
    void shouldCreateMappingIssues() throws IOException {
        //given
        List<SapObject> sapObjects = List.of(
                new SapObject("AX-12-TS0001", "SAP1"),
                new SapObject("AX-12-TS0002", "SAP2"),
                new SapObject("AX-12-TS0003", "SAP3")
        );
        List<DmsObject> dmsObjects = List.of(
                new DmsObject("DMS1", "Test dms", "ax-12-ts0001"),
                new DmsObject("DMS2", "Test dms", ""),
                new DmsObject("DMS3", "Test dms", "AX-12-TS9999"),
                new DmsObject("DMS4", "Test dms", "AX-12-TS0002"),
                new DmsObject("DMS5", "Test dms", "AX-12-TS0002")
        );
        Mockito.when(csvService.readSapObjects(any())).thenReturn(sapObjects);
        Mockito.when(csvService.readDmsObjects(any())).thenReturn(dmsObjects);

        //when
        subject.importMapping(PATH);
        //then
        Mockito.verify(mappingIssueRepository).saveAll(issuesArgumentCaptor.capture());
        Mockito.verify(objectMappingRepository).saveAll(mappingsArgumentCaptor.capture());

        List<MappingIssue> issues = issuesArgumentCaptor.getValue();
        List<ObjectMapping> mappings = mappingsArgumentCaptor.getValue();

        assertEquals(6, issues.size());

        Assertions.assertThat(issues)
                .extracting(
                        MappingIssue::getObjectCode,
                        MappingIssue::getCode,
                        MappingIssue::getSide
                )
                .containsExactlyInAnyOrder(
                        tuple("AX-12-TS0002", MappingIssueCode.SAP_NOT_MAPPED, Side.SAP),
                        tuple("AX-12-TS0003", MappingIssueCode.SAP_NOT_MAPPED, Side.SAP),
                        tuple("DMS2", MappingIssueCode.DMS_REF_EMPTY, Side.DMS),
                        tuple("DMS3", MappingIssueCode.DMS_REF_NOT_FOUND, Side.DMS),
                        tuple("DMS4", MappingIssueCode.DMS_REF_CONFLICT, Side.DMS),
                        tuple("DMS5", MappingIssueCode.DMS_REF_CONFLICT, Side.DMS)
                );


        assertEquals(1, mappings.size());
        assertEquals("AX-12-TS0001", mappings.get(0).getSapCode());
        assertEquals("DMS1", mappings.get(0).getDmsCode());
    }
}
