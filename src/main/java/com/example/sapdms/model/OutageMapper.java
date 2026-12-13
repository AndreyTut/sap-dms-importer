package com.example.sapdms.model;

import com.example.sapdms.dto.OutageResponse;
import com.example.sapdms.entity.Outage;

import java.time.OffsetDateTime;
import java.time.ZoneId;

public class OutageMapper {

    public static final ZoneId ZONE_ID = ZoneId.of("Europe/Kyiv");

    public static OutageResponse outageToOutageResponse(Outage outage) {

        return new OutageResponse(
                outage.getSapOutageId(),
                outage.getDmsCode(),
                outage.getSourceTechPlace(),
                outage.getOutageType(),
                outage.getStatus(),
                outage.getReasonCode(),
                OffsetDateTime.ofInstant(outage.getStartTime(), ZONE_ID),
                outage.getEndTime() == null
                        ? null
                        : OffsetDateTime.ofInstant(outage.getEndTime(), ZONE_ID),
                outage.getCustomers(),
                outage.getComment(),
                OffsetDateTime.ofInstant(outage.getSourceChangedAt(), ZONE_ID)
        );
    }
}
