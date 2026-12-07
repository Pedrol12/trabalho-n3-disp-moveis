package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.domain.rail.TrunkAxis;

import java.time.LocalDate;
import java.util.List;

public final class RailDtos {

    private RailDtos() {}

    public record LocomotiveRequest(
        @NotBlank String locomotiveCode,
        @NotBlank String modelPower,
        @NotBlank String operatorAxis
    ) {}

    public record WagonRequest(
        @NotBlank String wagonCode,
        @NotBlank String product,
        @NotBlank String capacity,
        @NotBlank String originTerminal,
        @NotBlank String destinationTerminal,
        String locomotiveCode
    ) {}

    public record TrainCompositionRequest(
        @NotBlank String prefix,
        @NotNull TrunkAxis trunkAxis,
        @NotBlank String originState,
        @NotBlank String destinationTerminal,
        @NotBlank String commodity,
        int wagonCount,
        double lengthKm,
        int tonnage,
        @NotNull LocalDate scheduledDate,
        int arrivalHour,
        int durationHours,
        String trainColorHex
    ) {}

    public record TrainHourlySnapshotDto(
        Long id,
        String prefix,
        TrunkAxis trunkAxis,
        String trunkAxisTitle,
        String originState,
        String destinationTerminal,
        String commodity,
        int wagonCount,
        double lengthKm,
        int tonnage,
        LocalDate scheduledDate,
        int arrivalHour,
        int departureHour,
        int durationHours,
        String scheduleWindowFormatted,
        String trainColorHex,
        boolean occupyingPera,
        boolean approaching,
        double loopProgress,
        boolean loaded,
        String statusAtHour
    ) {}

    public record PeraHourlyStateResponse(
        LocalDate date,
        int queryHour,
        String queryHourFormatted,
        int activeAmvBranches,
        int totalBranches,
        TrainHourlySnapshotDto occupyingTrain,
        List<TrainHourlySnapshotDto> approachingTrains,
        List<TrainHourlySnapshotDto> dailySchedule
    ) {}
}

