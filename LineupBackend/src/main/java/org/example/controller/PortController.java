package org.example.controller;

import jakarta.validation.Valid;
import org.example.domain.port.*;
import org.example.dto.PortDtos.*;
import org.example.service.PortService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/port")
public class PortController {

    private final PortService portService;

    public PortController(PortService portService) {
        this.portService = portService;
    }

    @GetMapping("/categories")
    public List<CargoCategoryDto> getCategories() {
        return portService.getAllCargoCategories();
    }

    @GetMapping("/lineup")
    public PaginatedBerthsResponse getPaginatedLineup(
        @RequestParam(name = "categories", required = false) List<CargoCategory> categories,
        @RequestParam(name = "search", required = false) String search,
        @RequestParam(name = "page", defaultValue = "1") int page,
        @RequestParam(name = "pageSize", defaultValue = "5") int pageSize
    ) {
        return portService.getPaginatedLineup(categories, search, page, pageSize);
    }

    @GetMapping("/metrics")
    public LineupKpiMetricsDto getMetrics(
        @RequestParam(name = "categories", required = false) List<CargoCategory> categories,
        @RequestParam(name = "search", required = false) String search
    ) {
        return portService.getLineupMetrics(categories, search);
    }

    // =========================================================================
    // BERÇOS (CRUD)
    // =========================================================================
    @GetMapping("/berths")
    public List<BerthEntity> getBerths(
        @RequestParam(name = "categories", required = false) List<CargoCategory> categories,
        @RequestParam(name = "search", required = false) String search
    ) {
        return portService.findBerths(categories, search);
    }

    @GetMapping("/berths/{id}")
    public BerthEntity getBerthById(@PathVariable("id") String id) {
        return portService.getBerthById(id);
    }

    @PostMapping("/berths")
    @ResponseStatus(HttpStatus.CREATED)
    public BerthEntity createBerth(@Valid @RequestBody BerthRequest request) {
        return portService.createBerth(request);
    }

    @PutMapping("/berths/{id}")
    public BerthEntity updateBerth(@PathVariable("id") String id, @Valid @RequestBody BerthRequest request) {
        return portService.updateBerth(id, request);
    }

    @DeleteMapping("/berths/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBerth(@PathVariable("id") String id) {
        portService.deleteBerth(id);
    }

    @GetMapping("/berths/{id}/available-slot")
    public AvailableSlotDto findAvailableSlot(
        @PathVariable("id") String id,
        @RequestParam(name = "preferredDuration", defaultValue = "3.0") double preferredDuration,
        @RequestParam(name = "ignoreScheduleId", required = false) Long ignoreScheduleId,
        @RequestParam(name = "refStart", required = false) Double refStart,
        @RequestParam(name = "refEnd", required = false) Double refEnd
    ) {
        return portService.findAvailableSlotInBerth(id, preferredDuration, ignoreScheduleId, refStart, refEnd);
    }

    // =========================================================================
    // ATRACAÇÕES / CHEGADA DE NAVIOS (SHIP SCHEDULES CRUD)
    // =========================================================================
    @GetMapping("/schedules")
    public List<ShipScheduleEntity> getSchedules(@RequestParam(name = "berthId", required = false) String berthId) {
        return portService.getAllShipSchedules(berthId);
    }

    @PostMapping("/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    public ShipScheduleEntity createSchedule(@Valid @RequestBody ShipScheduleRequest request) {
        return portService.createShipSchedule(request);
    }

    @PutMapping("/schedules/{id}")
    public ShipScheduleEntity updateSchedule(@PathVariable("id") Long id, @Valid @RequestBody ShipScheduleRequest request) {
        return portService.updateShipSchedule(id, request);
    }

    @PatchMapping("/schedules/{id}/window")
    public ShipScheduleEntity moveOrResizeSchedule(
        @PathVariable("id") Long id,
        @RequestBody ShipScheduleWindowUpdateRequest request
    ) {
        return portService.moveOrResizeShipSchedule(id, request);
    }

    @DeleteMapping("/schedules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchedule(@PathVariable("id") Long id) {
        portService.deleteShipSchedule(id);
    }

    // =========================================================================
    // CATÁLOGO DE NAVIOS (CRUD)
    // =========================================================================
    @GetMapping("/vessels")
    public List<RegisteredVesselEntity> getVessels() {
        return portService.getAllVessels();
    }

    @PostMapping("/vessels")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisteredVesselEntity createVessel(@RequestBody RegisteredVesselEntity vessel) {
        return portService.createVessel(vessel);
    }

    @PutMapping("/vessels/{imoCode}")
    public RegisteredVesselEntity updateVessel(@PathVariable("imoCode") String imoCode, @RequestBody RegisteredVesselEntity vessel) {
        return portService.updateVessel(imoCode, vessel);
    }

    @DeleteMapping("/vessels/{imoCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVessel(@PathVariable("imoCode") String imoCode) {
        portService.deleteVessel(imoCode);
    }

    // =========================================================================
    // CATÁLOGO DE CARGAS PORTUÁRIAS (CRUD)
    // =========================================================================
    @GetMapping("/cargos")
    public List<PortCargoCatalogEntity> getPortCargos() {
        return portService.getAllPortCargos();
    }

    @PostMapping("/cargos")
    @ResponseStatus(HttpStatus.CREATED)
    public PortCargoCatalogEntity createPortCargo(@RequestBody PortCargoCatalogEntity cargo) {
        return portService.savePortCargo(cargo);
    }

    @PutMapping("/cargos/{productCode}")
    public PortCargoCatalogEntity updatePortCargo(@PathVariable("productCode") String productCode, @RequestBody PortCargoCatalogEntity cargo) {
        cargo.setProductCode(productCode);
        return portService.savePortCargo(cargo);
    }

    @DeleteMapping("/cargos/{productCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePortCargo(@PathVariable("productCode") String productCode) {
        portService.deletePortCargo(productCode);
    }

    // =========================================================================
    // TÁBUAS DE MARÉS (30 EM 30 MINUTOS)
    // =========================================================================
    @GetMapping("/tides")
    public List<TideTableSummaryDto> getTideSummaries() {
        return portService.getAllTideTableSummaries();
    }

    @GetMapping("/tides/full")
    public List<TideTableEntity> getAllTideTablesFull() {
        return portService.getAllTideTablesFull();
    }

    @GetMapping("/tides/active")
    public TideTableEntity getActiveTideTable() {
        return portService.getActiveTideTable();
    }

    @GetMapping("/tides/{id}")
    public TideTableEntity getTideTableById(@PathVariable("id") Long id) {
        return portService.getTideTableById(id);
    }

    @PostMapping("/tides/{id}/activate")
    public TideTableSummaryDto activateTideTable(@PathVariable("id") Long id) {
        return portService.activateTideTable(id);
    }

    @PatchMapping("/tides/{id}/day-status")
    public TideTableSummaryDto updateDayTideStatus(
        @PathVariable("id") Long id,
        @RequestBody TideDayStatusUpdateRequest request
    ) {
        return portService.updateDayTideStatus(id, request);
    }

    @PostMapping("/tides/import-csv")
    @ResponseStatus(HttpStatus.CREATED)
    public TideTableEntity importTideCsv(@RequestBody TideCsvImportRequest request) throws IOException {
        byte[] bytes = (request.csvContent() != null ? request.csvContent() : "").getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return portService.parseAndSaveTideCsv(
            request.monthKey() != null && !request.monthKey().isBlank() ? request.monthKey() : "Mês Importado (30 Dias)",
            request.monthLabel() != null && !request.monthLabel().isBlank() ? request.monthLabel() : "Mês Importado",
            request.fileName() != null && !request.fileName().isBlank() ? request.fileName() : "importado.csv",
            new java.io.ByteArrayInputStream(bytes),
            request.activate()
        );
    }

    @PostMapping(value = "/tides/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TideTableEntity> uploadTideCsv(
        @RequestParam("file") MultipartFile file,
        @RequestParam(defaultValue = "Mês Importado (30 Dias)") String monthKey,
        @RequestParam(defaultValue = "Mês Importado") String monthLabel,
        @RequestParam(defaultValue = "true") boolean activate
    ) throws IOException {
        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "upload.csv";
        TideTableEntity saved = portService.parseAndSaveTideCsv(monthKey, monthLabel, fileName, file.getInputStream(), activate);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}

