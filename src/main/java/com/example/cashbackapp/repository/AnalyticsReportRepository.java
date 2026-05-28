package com.example.cashbackapp.repository;

import com.example.cashbackapp.model.AnalyticsReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// extends JpaRepository<AnalyticsReport, Long>
// Наследует все готовые методы от JpaRepository для запросов в БД
public interface AnalyticsReportRepository extends JpaRepository<AnalyticsReport, Long> {
    List<AnalyticsReport> findByUserId(Long userId);
}
