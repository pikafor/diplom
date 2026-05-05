package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.ReportRequest;
import com.diplom.diplom.dto.response.ReportResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.ReportService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;
    private final UserService userService;

    @PostMapping("/generate")
    public ResponseEntity<ReportResponse> generateReport(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ReportRequest request) {

        System.out.println("=== CONTROLLER RECEIVED ===");
        System.out.println("reportType: " + request.getReportType());
        System.out.println("reportFormat: " + request.getReportFormat());
        System.out.println("startDate: " + request.getStartDate());
        System.out.println("endDate: " + request.getEndDate());
        System.out.println("===========================");

        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(reportService.generateReport(user, request));
    }

    @GetMapping
    public ResponseEntity<List<ReportResponse>> getUserReports(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(reportService.getUserReports(user));
    }

    @GetMapping("/{reportId}")
    public ResponseEntity<ReportResponse> getReportById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long reportId) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(reportService.getReportById(reportId, user));
    }

    @GetMapping("/type/{reportType}")
    public ResponseEntity<List<ReportResponse>> getReportsByType(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String reportType) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(reportService.getReportsByType(user, reportType));
    }
}