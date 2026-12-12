
package com.placement.preparation.controller;

import com.placement.preparation.service.AdzunaJobImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/adzuna")
public class AdzunaJobImportController {

    private final AdzunaJobImportService importService;

    public AdzunaJobImportController(
            AdzunaJobImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importJobs() {
        int importedCount = importService.importJobsFromAdzuna();

        return ResponseEntity.ok(Map.of(
                "message", "Adzuna job import completed.",
                "importedCount", importedCount
        ));
    }
}
