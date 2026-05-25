package com.example.cashbackapp.repository;

import com.example.cashbackapp.model.AnalyticsReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnalyticsReportRepository extends JpaRepository<AnalyticsReport, Long> {
    List<AnalyticsReport> findByUserId(Long userId);
}
