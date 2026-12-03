package com.sparelink.controller;

import com.sparelink.dto.CreateReportRequest;
import com.sparelink.model.Report;
import com.sparelink.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<?> submitReport(@RequestBody CreateReportRequest req) {
        try {
            Report report = reportService.submitReport(req);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Report>> getOpenReports() {
        return ResponseEntity.ok(reportService.getOpenReports());
    }
}
