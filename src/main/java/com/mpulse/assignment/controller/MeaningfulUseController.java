package com.mpulse.assignment.controller;


import com.mpulse.assignment.service.impl.MeaningfulUseServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("v1/meaningful-use")
@Slf4j
public class MeaningfulUseController {

    private final MeaningfulUseServiceImpl service;

    public MeaningfulUseController(MeaningfulUseServiceImpl service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MeaningfulUseServiceImpl.StateData>> getByYear(
            @RequestParam(defaultValue = "2014") String year) {
        log.info("Received request for meaningful use data, year={}", year);
        List<MeaningfulUseServiceImpl.StateData> data = service.getMeaningfulUseData(year);
        log.info("Returning {} records for year={}", data.size(), year);
        return ResponseEntity.ok(data);
    }
}
