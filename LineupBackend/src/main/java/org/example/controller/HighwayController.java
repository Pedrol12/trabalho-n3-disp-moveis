package org.example.controller;

import jakarta.validation.Valid;
import org.example.domain.highway.*;
import org.example.dto.HighwayDtos.*;
import org.example.service.HighwayService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/highway")
public class HighwayController {

    private final HighwayService highwayService;

    public HighwayController(HighwayService highwayService) {
        this.highwayService = highwayService;
    }

    @GetMapping("/summary")
    public HighwayGanttSummaryDto getSummary() {
        return highwayService.getGanttSummary();
    }

    // =========================================================================
    // DOCAS & GATES RODOVIÁRIOS (180 LINHAS DO GANTT)
    // =========================================================================
    @GetMapping("/lines")
    public List<HighwayLineWithTrucksDto> getLines(
            @RequestParam(name = "sectorName", required = false) String sectorName,
            @RequestParam(name = "fromLine", required = false) Integer fromLine,
            @RequestParam(name = "toLine", required = false) Integer toLine,
            @RequestParam(name = "includeTrucks", defaultValue = "true") boolean includeTrucks) {
        return highwayService.getLines(sectorName, fromLine, toLine, includeTrucks);
    }

    @GetMapping("/lines/{lineNumber}")
    public HighwayLineWithTrucksDto getLineByNumber(@PathVariable("lineNumber") Integer lineNumber) {
        return highwayService.getLineByNumber(lineNumber);
    }

    @PostMapping("/lines")
    @ResponseStatus(HttpStatus.CREATED)
    public HighwayLineEntity createLine(@Valid @RequestBody HighwayLineRequest request) {
        return highwayService.createLine(request);
    }

    @PutMapping("/lines/{lineNumber}")
    public HighwayLineEntity updateLine(
            @PathVariable("lineNumber") Integer lineNumber,
            @Valid @RequestBody HighwayLineRequest request) {
        return highwayService.updateLine(lineNumber, request);
    }

    @DeleteMapping("/lines/{lineNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLine(@PathVariable("lineNumber") Integer lineNumber) {
        highwayService.deleteLine(lineNumber);
    }

    // =========================================================================
    // AGENDAMENTOS DE CAMINHÕES (SLOTS DE 15 MINUTOS)
    // =========================================================================
    @GetMapping("/schedules")
    public List<TruckScheduleEntity> getSchedules(
            @RequestParam(name = "lineNumber", required = false) Integer lineNumber,
            @RequestParam(name = "limit", defaultValue = "300") int limit) {
        return highwayService.getTruckSchedules(lineNumber, limit);
    }

    @PostMapping("/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    public TruckScheduleEntity createSchedule(@Valid @RequestBody TruckScheduleRequest request) {
        return highwayService.createTruckSchedule(request);
    }

    @PutMapping("/schedules/{truckId}")
    public TruckScheduleEntity updateSchedule(
            @PathVariable("truckId") String truckId,
            @Valid @RequestBody TruckScheduleRequest request) {
        return highwayService.updateTruckSchedule(truckId, request);
    }

    @DeleteMapping("/schedules/{truckId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchedule(@PathVariable("truckId") String truckId) {
        highwayService.deleteTruckSchedule(truckId);
    }

    // =========================================================================
    // SETORES & ECOPÁTIOS REGULADORES
    // =========================================================================
    @GetMapping("/sectors")
    public List<HighwaySectorEntity> getSectors() {
        return highwayService.getAllSectors();
    }

    @PostMapping("/sectors")
    @ResponseStatus(HttpStatus.CREATED)
    public HighwaySectorEntity createSector(@RequestBody HighwaySectorEntity sector) {
        return highwayService.saveSector(sector);
    }

    @PutMapping("/sectors/{sectorCode}")
    public HighwaySectorEntity updateSector(@PathVariable("sectorCode") String sectorCode, @RequestBody HighwaySectorEntity sector) {
        sector.setSectorCode(sectorCode);
        return highwayService.saveSector(sector);
    }

    @DeleteMapping("/sectors/{sectorCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSector(@PathVariable("sectorCode") String sectorCode) {
        highwayService.deleteSector(sectorCode);
    }

    // =========================================================================
    // CAMINHÕES, FROTAS & TRANSPORTADORAS
    // =========================================================================
    @GetMapping("/trucks")
    public List<RegisteredTruckEntity> getRegisteredTrucks() {
        return highwayService.getAllRegisteredTrucks();
    }

    @PostMapping("/trucks")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisteredTruckEntity createRegisteredTruck(@RequestBody RegisteredTruckEntity truck) {
        return highwayService.saveRegisteredTruck(truck);
    }

    @PutMapping("/trucks/{truckCode}")
    public RegisteredTruckEntity updateRegisteredTruck(
            @PathVariable("truckCode") String truckCode,
            @RequestBody RegisteredTruckEntity truck) {
        truck.setTruckCode(truckCode);
        return highwayService.saveRegisteredTruck(truck);
    }

    @DeleteMapping("/trucks/{truckCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRegisteredTruck(@PathVariable("truckCode") String truckCode) {
        highwayService.deleteRegisteredTruck(truckCode);
    }

    // =========================================================================
    // CARGAS RODOVIÁRIAS (⬇ DESCARGA & ⬆ RETORNO)
    // =========================================================================
    @GetMapping("/cargos")
    public List<HighwayCargoEntity> getHighwayCargos() {
        return highwayService.getAllHighwayCargos();
    }

    @PostMapping("/cargos")
    @ResponseStatus(HttpStatus.CREATED)
    public HighwayCargoEntity createHighwayCargo(@RequestBody HighwayCargoEntity cargo) {
        return highwayService.saveHighwayCargo(cargo);
    }

    @PutMapping("/cargos/{cargoCode}")
    public HighwayCargoEntity updateHighwayCargo(@PathVariable("cargoCode") String cargoCode,
            @RequestBody HighwayCargoEntity cargo) {
        cargo.setCargoCode(cargoCode);
        return highwayService.saveHighwayCargo(cargo);
    }

    @DeleteMapping("/cargos/{cargoCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHighwayCargo(@PathVariable("cargoCode") String cargoCode) {
        highwayService.deleteHighwayCargo(cargoCode);
    }
}
