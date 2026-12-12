package com.skillgauge.controller;

import com.skillgauge.dto.Records.AnalysisResponse;
import com.skillgauge.dto.Records.AnalysisSummary;
import com.skillgauge.service.AnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/analyses")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AnalysisResponse analyze(@RequestParam("resume") MultipartFile resume,
                                    @RequestParam("jobDescription") String jobDescription,
                                    Authentication auth) {
        return analysisService.analyze(auth.getName(), resume, jobDescription);
    }

    @GetMapping
    public List<AnalysisSummary> history(Authentication auth) {
        return analysisService.history(auth.getName());
    }

    @GetMapping("/{id}")
    public AnalysisResponse get(@PathVariable Long id, Authentication auth) {
        return analysisService.get(auth.getName(), id);
    }
}
