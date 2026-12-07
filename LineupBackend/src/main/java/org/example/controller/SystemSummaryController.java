package org.example.controller;

import org.example.dto.HighwayDtos.HighwayGanttSummaryDto;
import org.example.dto.PortDtos.LineupKpiMetricsDto;
import org.example.dto.RailDtos.PeraHourlyStateResponse;
import org.example.service.HighwayService;
import org.example.service.PortService;
import org.example.service.RailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/status")
public class SystemSummaryController {

    private final PortService portService;
    private final RailService railService;
    private final HighwayService highwayService;

    public SystemSummaryController(PortService portService, RailService railService, HighwayService highwayService) {
        this.portService = portService;
        this.railService = railService;
        this.highwayService = highwayService;
    }

    @GetMapping
    public Map<String, Object> getSystemOverview() {
        LineupKpiMetricsDto portMetrics = portService.getLineupMetrics(null, null);
        PeraHourlyStateResponse railState = railService.getPeraStateAtDateAndHour(LocalDate.of(2026, 11, 4), 8);
        HighwayGanttSummaryDto highwaySummary = highwayService.getGanttSummary();

        Map<String, Object> stack = new LinkedHashMap<>();
        stack.put("javaVersion", System.getProperty("java.version"));
        stack.put("restFramework", "Spring Boot 4");
        stack.put("httpServer", "Spring Web MVC");
        stack.put("persistence", "Spring Data JPA");
        stack.put("orm", "Hibernate");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("system", "GemeoDigital — Porto de Santos (APS) • Backend REST API");
        response.put("technologyStack", stack);
        response.put("portModule", portMetrics);
        response.put("railModule", railState);
        response.put("highwayModule", highwaySummary);
        return response;
    }
}

