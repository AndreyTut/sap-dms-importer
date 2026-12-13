package com.example.sapdms.controller;

import com.example.sapdms.dto.OutageResponse;
import com.example.sapdms.service.OutageResponseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/outages")
public class OutageController {

    private final OutageResponseService responseService;

    public OutageController(OutageResponseService responseService) {
        this.responseService = responseService;
    }

    @GetMapping("/{outageId}")
    public OutageResponse getBySapOutageId(@PathVariable("outageId") String sapOutageId) {
        return responseService.getBySapOutageId(sapOutageId);
    }
}
