package com.example.sapdms.controller;

import com.example.sapdms.dto.DmsCode;
import com.example.sapdms.dto.MappingResponse;
import com.example.sapdms.service.MappingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/mapping")
public class ObjectMappingController {

    private final MappingService mappingService;

    public ObjectMappingController(MappingService mappingService) {
        this.mappingService = mappingService;
    }

    @PutMapping("/{sapCode}")
    public MappingResponse updateOrCreateMapping(@PathVariable String sapCode, @RequestBody DmsCode dmsCode) {
        return mappingService.updateOrCreateMapping(sapCode, dmsCode);
    }
}
