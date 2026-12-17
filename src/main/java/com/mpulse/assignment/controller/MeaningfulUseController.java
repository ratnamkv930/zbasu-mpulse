package com.mpulse.assignment.controller;


import com.mpulse.assignment.service.MeaningfulUseService;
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

    private final MeaningfulUseService service;

    public MeaningfulUseController(MeaningfulUseService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MeaningfulUseService.StateData>> getByYear(
            @RequestParam(defaultValue = "2014") String year) {
        log.info("Received request for meaningful use data, year={}", year);
        List<MeaningfulUseService.StateData> data = service.getMeaningfulUseData(year);
        log.info("Returning {} records for year={}", data.size(), year);
        return ResponseEntity.ok(data);
    }
}
