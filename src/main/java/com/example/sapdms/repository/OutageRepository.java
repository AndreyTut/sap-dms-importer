package com.example.sapdms.repository;

import com.example.sapdms.entity.Outage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;

public interface OutageRepository extends JpaRepository<Outage, Long> {

    String UPSERT = """
            INSERT into outage (sap_outage_id, dms_code, source_tech_place, outage_type, status, reason_code, start_time, end_time, customers, comment, source_changed_at)
            VALUES (:sapOutageId, :dmsCode, :sourceTechPlace, :outageType, :status, :reasonCode, :startTime, :endTime, :customers, :comment, :sourceChangedAt)
            ON CONFLICT (sap_outage_id)
            DO UPDATE SET
               dms_code = EXCLUDED.dms_code,
               source_tech_place = EXCLUDED.source_tech_place,
               outage_type = EXCLUDED.outage_type,
               status = EXCLUDED.status,
               reason_code = EXCLUDED.reason_code,
               start_time = EXCLUDED.start_time,
               end_time = EXCLUDED.end_time,
               customers = EXCLUDED.customers,
               comment = EXCLUDED.comment,
               source_changed_at = EXCLUDED.source_changed_at,
               updated_at = now()
            WHERE EXCLUDED.source_changed_at > outage.source_changed_at;
            """;

    @Modifying
    @Query(value = UPSERT, nativeQuery = true)
    int upsert(
            String sapOutageId,
            String dmsCode,
            String sourceTechPlace,
            String outageType,
            String status,
            String reasonCode,
            Instant startTime,
            Instant endTime,
            Integer customers,
            String comment,
            Instant sourceChangedAt
    );

    Optional<Outage> findBySapOutageId(String sapOutageId);
}
