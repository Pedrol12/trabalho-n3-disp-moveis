package org.example.controller;

import jakarta.validation.Valid;
import org.example.domain.rail.*;
import org.example.dto.RailDtos.*;
import org.example.service.RailService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rail")
public class RailController {

    private final RailService railService;

    public RailController(RailService railService) {
        this.railService = railService;
    }

    // =========================================================================
    // PERA FERROVIÁRIA FIPS — ESTADO HORÁRIO (00:00 ÀS 23:00)
    // =========================================================================
    @GetMapping("/pera/state")
    public PeraHourlyStateResponse getPeraState(
        @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam(name = "hour", defaultValue = "8") int hour
    ) {
        return railService.getPeraStateAtDateAndHour(date != null ? date : LocalDate.of(2026, 11, 4), hour);
    }

    @PostMapping("/pera/trains")
    @ResponseStatus(HttpStatus.CREATED)
    public TrainCompositionEntity createTrainComposition(@Valid @RequestBody TrainCompositionRequest request) {
        return railService.createTrainComposition(request);
    }

    @DeleteMapping("/pera/trains/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrainComposition(@PathVariable("id") Long id) {
        railService.deleteTrainComposition(id);
    }

    // =========================================================================
    // RAMAIS, MOEGAS SUBTERRÂNEAS & CHAVES AMV
    // =========================================================================
    @GetMapping("/branches")
    public List<RailTerminalBranchEntity> getBranches() {
        return railService.getAllBranches();
    }

    @PostMapping("/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public RailTerminalBranchEntity createBranch(@RequestBody RailTerminalBranchEntity branch) {
        return railService.saveBranch(branch);
    }

    @PutMapping("/branches/{code}")
    public RailTerminalBranchEntity updateBranch(@PathVariable("code") String code, @RequestBody RailTerminalBranchEntity branch) {
        branch.setCode(code);
        return railService.saveBranch(branch);
    }

    @PatchMapping("/branches/{code}/amv")
    public RailTerminalBranchEntity toggleAmv(@PathVariable("code") String code, @RequestParam(name = "active") boolean active) {
        return railService.toggleBranchAmvSwitch(code, active);
    }

    @DeleteMapping("/branches/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBranch(@PathVariable("code") String code) {
        railService.deleteBranch(code);
    }

    // =========================================================================
    // EIXOS DA SERRA DO MAR & PÁTIOS DE TRIAGEM FIPS
    // =========================================================================
    @GetMapping("/axes-yards")
    public List<RailAxisYardEntity> getAxesAndYards() {
        return railService.getAllAxesAndYards();
    }

    @PostMapping("/axes-yards")
    @ResponseStatus(HttpStatus.CREATED)
    public RailAxisYardEntity createAxisYard(@RequestBody RailAxisYardEntity entity) {
        return railService.saveAxisYard(entity);
    }

    @PutMapping("/axes-yards/{code}")
    public RailAxisYardEntity updateAxisYard(@PathVariable("code") String code, @RequestBody RailAxisYardEntity entity) {
        entity.setCode(code);
        return railService.saveAxisYard(entity);
    }

    @DeleteMapping("/axes-yards/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAxisYard(@PathVariable("code") String code) {
        railService.deleteAxisYard(code);
    }

    // =========================================================================
    // LOCOMOTIVAS & VAGÕES
    // =========================================================================
    @GetMapping("/locomotives")
    public List<LocomotiveEntity> getLocomotives() {
        return railService.getAllLocomotives();
    }

    @GetMapping("/locomotives/{code}")
    public LocomotiveEntity getLocomotive(@PathVariable("code") String code) {
        return railService.getLocomotiveByCode(code);
    }

    @PostMapping("/locomotives")
    @ResponseStatus(HttpStatus.CREATED)
    public LocomotiveEntity createLocomotive(@Valid @RequestBody LocomotiveRequest request) {
        return railService.saveLocomotive(request);
    }

    @PutMapping("/locomotives/{code}")
    public LocomotiveEntity updateLocomotive(@PathVariable("code") String code, @Valid @RequestBody LocomotiveRequest request) {
        return railService.saveLocomotive(new LocomotiveRequest(code, request.modelPower(), request.operatorAxis()));
    }

    @DeleteMapping("/locomotives/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLocomotive(@PathVariable("code") String code) {
        railService.deleteLocomotive(code);
    }

    @GetMapping("/wagons")
    public List<WagonEntity> getWagons(@RequestParam(name = "locomotiveCode", required = false) String locomotiveCode) {
        return railService.getAllWagons(locomotiveCode);
    }

    @PostMapping("/wagons")
    @ResponseStatus(HttpStatus.CREATED)
    public WagonEntity createWagon(@Valid @RequestBody WagonRequest request) {
        return railService.saveWagon(request);
    }

    @PutMapping("/wagons/{wagonCode}")
    public WagonEntity updateWagon(@PathVariable("wagonCode") String wagonCode, @Valid @RequestBody WagonRequest request) {
        return railService.saveWagon(new WagonRequest(
            wagonCode,
            request.product(),
            request.capacity(),
            request.originTerminal(),
            request.destinationTerminal(),
            request.locomotiveCode()
        ));
    }

    @DeleteMapping("/wagons/{wagonCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWagon(@PathVariable("wagonCode") String wagonCode) {
        railService.deleteWagon(wagonCode);
    }

    // =========================================================================
    // ALOCAÇÃO DE VAGÕES & CHEGADAS DE LOCOMOTIVAS
    // =========================================================================
    @GetMapping("/allocations")
    public List<WagonAllocationEntity> getWagonAllocations(@RequestParam(name = "locomotiveCode", required = false) String locomotiveCode) {
        return railService.getAllWagonAllocations(locomotiveCode);
    }

    @PostMapping("/allocations")
    @ResponseStatus(HttpStatus.CREATED)
    public WagonAllocationEntity createWagonAllocation(@RequestBody WagonAllocationEntity allocation) {
        return railService.saveWagonAllocation(allocation);
    }

    @PutMapping("/allocations/{allocationId}")
    public WagonAllocationEntity updateWagonAllocation(
        @PathVariable("allocationId") String allocationId,
        @RequestBody WagonAllocationEntity allocation
    ) {
        allocation.setAllocationId(allocationId);
        return railService.saveWagonAllocation(allocation);
    }

    @DeleteMapping("/allocations/{allocationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWagonAllocation(@PathVariable("allocationId") String allocationId) {
        railService.deleteWagonAllocation(allocationId);
    }

    @GetMapping("/arrivals")
    public List<LocomotiveArrivalEntity> getLocomotiveArrivals() {
        return railService.getAllLocomotiveArrivals();
    }

    @PostMapping("/arrivals")
    @ResponseStatus(HttpStatus.CREATED)
    public LocomotiveArrivalEntity createLocomotiveArrival(@RequestBody LocomotiveArrivalEntity arrival) {
        return railService.saveLocomotiveArrival(arrival);
    }

    @PutMapping("/arrivals/{arrivalId}")
    public LocomotiveArrivalEntity updateLocomotiveArrival(
        @PathVariable("arrivalId") String arrivalId,
        @RequestBody LocomotiveArrivalEntity arrival
    ) {
        arrival.setArrivalId(arrivalId);
        return railService.saveLocomotiveArrival(arrival);
    }

    @DeleteMapping("/arrivals/{arrivalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLocomotiveArrival(@PathVariable("arrivalId") String arrivalId) {
        railService.deleteLocomotiveArrival(arrivalId);
    }
}

