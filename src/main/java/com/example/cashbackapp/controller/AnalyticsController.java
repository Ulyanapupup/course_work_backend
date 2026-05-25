package com.example.cashbackapp.controller;

import com.example.cashbackapp.model.AnalyticsReport;
import com.example.cashbackapp.model.User;
import com.example.cashbackapp.repository.AnalyticsReportRepository;
import com.example.cashbackapp.security.user.SecurityUser;
import com.example.cashbackapp.service.AnalyticsService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final AnalyticsReportRepository reportRepository;

    @PostMapping("/analyze")
    public List<AnalyticsService.AnalysisResult> analyze(
            @RequestBody Map<String, List<Long>> request,
            @AuthenticationPrincipal SecurityUser securityUser) {

        List<Long> listIds = request.get("listIds");
        Long userId = securityUser.getUser().getId();
        return analyticsService.analyze(listIds, userId);
    }

    @PostMapping("/reports")
    public AnalyticsReport saveReport(@RequestBody AnalyticsReport report,
                                      @AuthenticationPrincipal SecurityUser securityUser) {
        User user = securityUser.getUser();
        report.setUser(user);

        // Устанавливаем дату создания, если не установлена
        if (report.getCreatedAt() == null) {
            report.setCreatedAt(LocalDateTime.now());
        }

        return reportRepository.save(report);
    }

    @GetMapping("/reports")
    public List<AnalyticsReport> getAllReports(@AuthenticationPrincipal SecurityUser securityUser) {
        return reportRepository.findByUserId(securityUser.getUser().getId());
    }

    @GetMapping("/reports/{id}")
    public AnalyticsReport getReport(@PathVariable Long id,
                                     @AuthenticationPrincipal SecurityUser securityUser) {
        AnalyticsReport report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Отчет не найден"));

        if (!report.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этому отчету");
        }

        return report;
    }

    @DeleteMapping("/reports/{id}")
    public void deleteReport(@PathVariable Long id,
                             @AuthenticationPrincipal SecurityUser securityUser) {
        AnalyticsReport report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Отчет не найден"));

        if (!report.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этому отчету");
        }

        reportRepository.deleteById(id);
    }
}