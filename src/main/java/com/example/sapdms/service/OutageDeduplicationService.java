package com.example.sapdms.service;

import com.example.sapdms.dto.OutageCsvRecord;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OutageDeduplicationService {

    private final OutageDateParser outageDateParser;

    public OutageDeduplicationService(OutageDateParser outageDateParser) {
        this.outageDateParser = outageDateParser;
    }

    public List<OutageCsvRecord> deduplicate(List<OutageCsvRecord> outages) {

        Map<String, OutageCsvRecord> outageMap = new HashMap<>();

        for (OutageCsvRecord outage : outages) {
            outageMap.merge(
                    outage.outageId(),
                    outage,
                    (ov, v) ->
                            outageDateParser.parse(ov.changedAt()).compareTo(outageDateParser.parse(v.changedAt())) > 0 ? ov : v
            );
        }
        return outageMap.values().stream()
                .toList();
    }
}
