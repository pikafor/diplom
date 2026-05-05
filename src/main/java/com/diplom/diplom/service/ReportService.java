package com.diplom.diplom.service;

import com.diplom.diplom.dto.request.ReportRequest;
import com.diplom.diplom.dto.response.ReportResponse;
import com.diplom.diplom.entity.User;

import java.util.List;

public interface ReportService {

    ReportResponse generateReport(User user, ReportRequest request);

    List<ReportResponse> getUserReports(User user);

    ReportResponse getReportById(Long reportId, User user);

    List<ReportResponse> getReportsByType(User user, String reportType);
}