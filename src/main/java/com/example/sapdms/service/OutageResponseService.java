package com.example.sapdms.service;

import com.example.sapdms.dto.OutageResponse;
import com.example.sapdms.entity.Outage;
import com.example.sapdms.exceptions.OutageNotFoundException;
import com.example.sapdms.model.OutageMapper;
import com.example.sapdms.repository.OutageRepository;
import org.springframework.stereotype.Service;

@Service
public class OutageResponseService {

    private final OutageRepository outageRepository;

    public OutageResponseService(OutageRepository outageRepository) {
        this.outageRepository = outageRepository;
    }

    public OutageResponse getBySapOutageId(String sapOutageId) {
        Outage outage = outageRepository.findBySapOutageId(sapOutageId)
                .orElseThrow(()->new OutageNotFoundException(sapOutageId));

        return OutageMapper.outageToOutageResponse(outage);
    }
}
