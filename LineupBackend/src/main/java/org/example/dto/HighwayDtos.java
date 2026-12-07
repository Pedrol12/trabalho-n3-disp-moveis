package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.domain.highway.TruckScheduleEntity;

import java.util.List;

public final class HighwayDtos {

    private HighwayDtos() {}

    public record HighwayLineRequest(
        Integer lineNumber,
        @NotBlank String lineCode,
        @NotBlank String sectorName,
        @NotBlank String cargoProfile,
        String sectorColorHex
    ) {}

    public record TruckScheduleRequest(
        String truckId,
        @NotNull Integer lineNumber,
        @NotBlank String plateAndFleet,
        @NotBlank String carrierName,
        @NotBlank String unloadingProduct,
        @NotBlank String loadingProduct,
        double tonnage,
        Integer startSlot,
        Integer endSlot,
        Integer startDay,
        Integer startHour,
        Integer startMinute,
        Integer endDay,
        Integer endHour,
        Integer endMinute,
        String colorHex
    ) {}

    public record HighwayLineWithTrucksDto(
        Integer lineNumber,
        String lineCode,
        String sectorName,
        String cargoProfile,
        String sectorColorHex,
        int truckCount,
        List<TruckScheduleEntity> trucks
    ) {}

    public record HighwayGanttSummaryDto(
        int totalLines,
        int totalSectors,
        long totalScheduledTrucks,
        int totalSlotsMonth,
        int slotsPerDay,
        int slotMinutes
    ) {}
}

