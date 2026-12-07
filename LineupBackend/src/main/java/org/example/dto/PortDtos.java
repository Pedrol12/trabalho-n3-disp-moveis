package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.domain.port.CargoCategory;

import java.util.List;
import java.util.Set;

public final class PortDtos {

    private PortDtos() {}

    public record CargoCategoryDto(
        String code,
        String fullName,
        String shortName,
        int officialBerthCount,
        String badgeColorHex
    ) {}

    public record BerthRequest(
        @NotBlank String id,
        @NotBlank String name,
        String sectorName,
        String maxDraft,
        @NotNull CargoCategory category
    ) {}

    public record ShipScheduleRequest(
        @NotBlank String berthId,
        @NotBlank String shipName,
        String unloadingProduct,
        String loadingProduct,
        int tonnage,
        double startDay,
        double endDay,
        String stripeColorHex,
        String status
    ) {}

    public record ShipScheduleWindowUpdateRequest(
        double startDay,
        double endDay,
        String targetBerthId
    ) {}

    public record TideDayStatusUpdateRequest(
        int day,
        double baseHeightMeters,
        boolean highTide
    ) {}

    public record TideCsvImportRequest(
        String monthKey,
        String monthLabel,
        String fileName,
        String csvContent,
        boolean activate
    ) {}

    public record TideTableSummaryDto(
        Long id,
        String monthKey,
        String monthLabel,
        String sourceFileName,
        boolean activeMonth,
        int totalMeasurements,
        Set<Integer> lowTideDays
    ) {}

    public record LineupKpiMetricsDto(
        int totalBerths,
        int visibleBerths,
        int totalScheduledShips,
        long totalTonnage,
        double averageOccupancyPercent,
        String activeTideMonthKey,
        Set<Integer> lowTideDays
    ) {}

    public record AvailableSlotDto(
        String berthId,
        double preferredDurationDays,
        boolean found,
        double startDay,
        double endDay,
        double minAllowedStartDay,
        double maxAllowedEndDay
    ) {}

    public record PaginatedBerthsResponse(
        int page,
        int pageSize,
        int totalItems,
        int totalPages,
        LineupKpiMetricsDto metrics,
        List<?> items
    ) {}
}

