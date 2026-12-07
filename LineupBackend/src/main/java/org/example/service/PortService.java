package org.example.service;

import org.example.domain.port.*;
import org.example.dto.PortDtos.*;
import org.example.exception.BusinessRuleException;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.port.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PortService {

    private final BerthRepository berthRepository;
    private final ShipScheduleRepository shipScheduleRepository;
    private final RegisteredVesselRepository vesselRepository;
    private final PortCargoCatalogRepository cargoCatalogRepository;
    private final TideTableRepository tideTableRepository;
    private final TideMeasurementRepository tideMeasurementRepository;

    public PortService(
        BerthRepository berthRepository,
        ShipScheduleRepository shipScheduleRepository,
        RegisteredVesselRepository vesselRepository,
        PortCargoCatalogRepository cargoCatalogRepository,
        TideTableRepository tideTableRepository,
        TideMeasurementRepository tideMeasurementRepository
    ) {
        this.berthRepository = berthRepository;
        this.shipScheduleRepository = shipScheduleRepository;
        this.vesselRepository = vesselRepository;
        this.cargoCatalogRepository = cargoCatalogRepository;
        this.tideTableRepository = tideTableRepository;
        this.tideMeasurementRepository = tideMeasurementRepository;
    }

    @Transactional(readOnly = true)
    public List<CargoCategoryDto> getAllCargoCategories() {
        return Arrays.stream(CargoCategory.values())
            .map(c -> new CargoCategoryDto(
                c.name(),
                c.getFullName(),
                c.getShortName(),
                c.getOfficialBerthCount(),
                c.getBadgeColorHex()
            ))
            .toList();
    }

    // =========================================================================
    // BERÇOS & LINEUP
    // =========================================================================
    @Transactional(readOnly = true)
    public List<BerthEntity> findBerths(List<CargoCategory> categories, String search) {
        List<BerthEntity> all = (categories == null || categories.isEmpty())
            ? berthRepository.findAllByOrderByDisplayOrderAsc()
            : berthRepository.findByCategoryInOrderByDisplayOrderAsc(categories);

        if (search == null || search.isBlank()) {
            return all;
        }
        String q = search.trim().toLowerCase();
        return all.stream()
            .filter(b -> matchesBerthSearch(b, q))
            .toList();
    }

    private boolean matchesBerthSearch(BerthEntity b, String q) {
        if (b.getId().toLowerCase().contains(q)
            || b.getName().toLowerCase().contains(q)
            || b.getSectorName().toLowerCase().contains(q)
            || b.getCategory().getShortName().toLowerCase().contains(q)
            || b.getCategory().getFullName().toLowerCase().contains(q)) {
            return true;
        }
        for (ShipScheduleEntity s : b.getSchedules()) {
            if (s.getShipName().toLowerCase().contains(q)
                || s.getUnloadingProduct().toLowerCase().contains(q)
                || s.getLoadingProduct().toLowerCase().contains(q)
                || s.getStatus().toLowerCase().contains(q)) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public PaginatedBerthsResponse getPaginatedLineup(List<CargoCategory> categories, String search, int page, int pageSize) {
        List<BerthEntity> allBerths = berthRepository.findAllByOrderByDisplayOrderAsc();
        List<BerthEntity> filtered = findBerths(categories, search);

        int safeSize = Math.max(1, Math.min(100, pageSize));
        int totalItems = filtered.size();
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / safeSize);
        int safePage = Math.max(1, Math.min(totalPages, page));

        int fromIdx = (safePage - 1) * safeSize;
        int toIdx = Math.min(totalItems, fromIdx + safeSize);
        List<BerthEntity> pageItems = fromIdx < totalItems ? filtered.subList(fromIdx, toIdx) : List.of();

        LineupKpiMetricsDto metrics = computeKpiMetrics(allBerths, filtered);
        return new PaginatedBerthsResponse(safePage, safeSize, totalItems, totalPages, metrics, pageItems);
    }

    @Transactional(readOnly = true)
    public LineupKpiMetricsDto getLineupMetrics(List<CargoCategory> categories, String search) {
        List<BerthEntity> allBerths = berthRepository.findAllByOrderByDisplayOrderAsc();
        List<BerthEntity> filtered = findBerths(categories, search);
        return computeKpiMetrics(allBerths, filtered);
    }

    private LineupKpiMetricsDto computeKpiMetrics(List<BerthEntity> allBerths, List<BerthEntity> visibleBerths) {
        int totalShips = 0;
        long totalTonnage = 0L;
        double occupiedDaysSum = 0.0;

        for (BerthEntity b : visibleBerths) {
            for (ShipScheduleEntity s : b.getSchedules()) {
                totalShips++;
                totalTonnage += s.getTonnage();
                occupiedDaysSum += Math.max(0.0, s.getDurationDays());
            }
        }

        double maxPossibleDays = Math.max(1, visibleBerths.size()) * 30.0;
        double occupancyPercent = visibleBerths.isEmpty() ? 0.0 : Math.min(100.0, (occupiedDaysSum / maxPossibleDays) * 100.0);

        Optional<TideTableEntity> activeTideOpt = tideTableRepository.findFirstByActiveMonthTrue();
        String activeMonthKey = activeTideOpt.map(TideTableEntity::getMonthKey).orElse("N/A");
        Set<Integer> lowTideDays = activeTideOpt.map(TideTableEntity::computeLowTideDays).orElse(Set.of());

        return new LineupKpiMetricsDto(
            allBerths.size(),
            visibleBerths.size(),
            totalShips,
            totalTonnage,
            Math.round(occupancyPercent * 10.0) / 10.0,
            activeMonthKey,
            lowTideDays
        );
    }

    @Transactional(readOnly = true)
    public BerthEntity getBerthById(String id) {
        return berthRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Berço não encontrado: " + id));
    }

    public BerthEntity createBerth(BerthRequest req) {
        if (berthRepository.existsById(req.id().trim())) {
            throw new BusinessRuleException("Já existe um berço com o código: " + req.id());
        }
        BerthEntity berth = new BerthEntity(
            req.id().trim(),
            req.name().trim(),
            (req.sectorName() == null || req.sectorName().isBlank()) ? "Santos APS" : req.sectorName().trim(),
            (req.maxDraft() == null || req.maxDraft().isBlank()) ? "14.0m" : req.maxDraft().trim(),
            req.category(),
            0
        );
        return berthRepository.save(berth);
    }

    public BerthEntity updateBerth(String id, BerthRequest req) {
        BerthEntity berth = getBerthById(id);
        berth.setName(req.name().trim());
        if (req.sectorName() != null && !req.sectorName().isBlank()) {
            berth.setSectorName(req.sectorName().trim());
        }
        if (req.maxDraft() != null && !req.maxDraft().isBlank()) {
            berth.setMaxDraft(req.maxDraft().trim());
        }
        if (req.category() != null) {
            berth.setCategory(req.category());
        }
        return berthRepository.save(berth);
    }

    public void deleteBerth(String id) {
        BerthEntity berth = getBerthById(id);
        berthRepository.delete(berth);
    }

    @Transactional(readOnly = true)
    public AvailableSlotDto findAvailableSlotInBerth(String berthId, double preferredDuration, Long ignoreScheduleId, Double refStart, Double refEnd) {
        BerthEntity berth = getBerthById(berthId);
        Set<Integer> lowTideDays = getActiveLowTideDays();
        double[] slot = berth.findFirstAvailableSlot(preferredDuration, lowTideDays);
        double minStart = refStart != null ? berth.getMinAllowedStartDay(ignoreScheduleId, refStart, lowTideDays) : 1.0;
        double maxEnd = refEnd != null ? berth.getMaxAllowedEndDay(ignoreScheduleId, refEnd, lowTideDays) : 30.0;
        if (slot == null) {
            return new AvailableSlotDto(berthId, preferredDuration, false, -1, -1, minStart, maxEnd);
        }
        return new AvailableSlotDto(berthId, preferredDuration, true, slot[0], slot[1], minStart, maxEnd);
    }

    // =========================================================================
    // ATRACAÇÕES / PROGRAMAÇÃO DE NAVIOS (SHIP SCHEDULES)
    // =========================================================================
    @Transactional(readOnly = true)
    public List<ShipScheduleEntity> getAllShipSchedules(String berthId) {
        if (berthId != null && !berthId.isBlank()) {
            return shipScheduleRepository.findByBerth_IdOrderByStartDayAsc(berthId);
        }
        return berthRepository.findAllByOrderByDisplayOrderAsc().stream()
            .flatMap(b -> b.getSchedules().stream())
            .toList();
    }

    public ShipScheduleEntity createShipSchedule(ShipScheduleRequest req) {
        BerthEntity berth = getBerthById(req.berthId());
        validateShipPeriod(berth, req.startDay(), req.endDay(), null);

        String color = req.stripeColorHex();
        if (color == null || color.isBlank()) {
            color = inferColorFromStatus(req.status());
        }

        ShipScheduleEntity schedule = new ShipScheduleEntity(
            req.shipName().trim(),
            req.unloadingProduct(),
            req.loadingProduct(),
            req.tonnage() > 0 ? req.tonnage() : 50000,
            req.startDay(),
            req.endDay(),
            color,
            req.status() != null && !req.status().isBlank() ? req.status().trim() : "Programado"
        );
        berth.addScheduleInternal(schedule);
        return shipScheduleRepository.save(schedule);
    }

    public ShipScheduleEntity updateShipSchedule(Long scheduleId, ShipScheduleRequest req) {
        ShipScheduleEntity existing = shipScheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new ResourceNotFoundException("Atracação não encontrada: " + scheduleId));

        BerthEntity targetBerth = getBerthById(req.berthId());
        validateShipPeriod(targetBerth, req.startDay(), req.endDay(), scheduleId);

        BerthEntity currentBerth = existing.getBerth();
        if (!currentBerth.getId().equals(targetBerth.getId())) {
            currentBerth.getSchedules().remove(existing);
            targetBerth.addScheduleInternal(existing);
        }

        existing.setShipName(req.shipName().trim());
        existing.setUnloadingProduct(req.unloadingProduct());
        existing.setLoadingProduct(req.loadingProduct());
        if (req.tonnage() > 0) existing.setTonnage(req.tonnage());
        existing.setStartDay(req.startDay());
        existing.setEndDay(req.endDay());
        if (req.status() != null && !req.status().isBlank()) {
            existing.setStatus(req.status().trim());
        }
        if (req.stripeColorHex() != null && !req.stripeColorHex().isBlank()) {
            existing.setStripeColorHex(req.stripeColorHex().trim());
        } else {
            existing.setStripeColorHex(inferColorFromStatus(existing.getStatus()));
        }

        targetBerth.getSchedules().sort(Comparator.comparingDouble(ShipScheduleEntity::getStartDay));
        return shipScheduleRepository.save(existing);
    }

    public ShipScheduleEntity moveOrResizeShipSchedule(Long scheduleId, ShipScheduleWindowUpdateRequest req) {
        ShipScheduleEntity existing = shipScheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new ResourceNotFoundException("Atracação não encontrada: " + scheduleId));

        BerthEntity targetBerth = (req.targetBerthId() != null && !req.targetBerthId().isBlank())
            ? getBerthById(req.targetBerthId())
            : existing.getBerth();

        validateShipPeriod(targetBerth, req.startDay(), req.endDay(), scheduleId);

        BerthEntity currentBerth = existing.getBerth();
        if (!currentBerth.getId().equals(targetBerth.getId())) {
            currentBerth.getSchedules().remove(existing);
            targetBerth.addScheduleInternal(existing);
        }

        existing.setStartDay(req.startDay());
        existing.setEndDay(req.endDay());
        targetBerth.getSchedules().sort(Comparator.comparingDouble(ShipScheduleEntity::getStartDay));
        return shipScheduleRepository.save(existing);
    }

    public void deleteShipSchedule(Long scheduleId) {
        ShipScheduleEntity existing = shipScheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new ResourceNotFoundException("Atracação não encontrada: " + scheduleId));
        BerthEntity berth = existing.getBerth();
        if (berth != null) {
            berth.getSchedules().remove(existing);
        }
        shipScheduleRepository.delete(existing);
    }

    private void validateShipPeriod(BerthEntity berth, double startDay, double endDay, Long ignoreScheduleId) {
        if (startDay < 1.0 || endDay > 30.0 || endDay <= startDay) {
            throw new BusinessRuleException("Janela inválida: o período deve estar entre os dias 1 e 30 e o dia de saída deve ser maior que o dia de chegada.");
        }
        ShipScheduleEntity conflict = berth.findConflictingShip(startDay, endDay, ignoreScheduleId);
        if (conflict != null) {
            throw new BusinessRuleException(String.format(
                "Colisão detectada no berço %s com o navio '%s' (Dias %.1f a %.1f).",
                berth.getId(), conflict.getShipName(), conflict.getStartDay(), conflict.getEndDay()
            ));
        }
        Optional<TideTableEntity> activeTide = tideTableRepository.findFirstByActiveMonthTrue();
        if (activeTide.isPresent()) {
            int lowDay = activeTide.get().findFirstLowTideDayInRange(startDay, endDay);
            if (lowDay != -1) {
                throw new BusinessRuleException(String.format(
                    "Conflito de Maré Baixa no Dia %02d (%s): é proibido atracar ou permanecer durante maré baixa.",
                    lowDay, activeTide.get().getMonthLabel()
                ));
            }
        }
    }

    private String inferColorFromStatus(String status) {
        if (status == null) return "#e67e22";
        String s = status.toLowerCase();
        if (s.contains("prioridade") || s.contains("operando")) return "#e74c3c";
        if (s.contains("confirmado")) return "#2ecc71";
        return "#e67e22";
    }

    // =========================================================================
    // CATÁLOGO DE NAVIOS (REGISTERED VESSELS)
    // =========================================================================
    @Transactional(readOnly = true)
    public List<RegisteredVesselEntity> getAllVessels() {
        return vesselRepository.findAll();
    }

    public RegisteredVesselEntity createVessel(RegisteredVesselEntity vessel) {
        if (vessel.getImoCode() == null || vessel.getImoCode().isBlank()) {
            vessel.setImoCode("IMO-" + (9800000 + vesselRepository.count() + 1));
        }
        return vesselRepository.save(vessel);
    }

    public RegisteredVesselEntity updateVessel(String imoCode, RegisteredVesselEntity updated) {
        RegisteredVesselEntity existing = vesselRepository.findById(imoCode)
            .orElseThrow(() -> new ResourceNotFoundException("Navio não encontrado: " + imoCode));
        String oldName = existing.getShipName();
        existing.setShipName(updated.getShipName());
        existing.setVesselClass(updated.getVesselClass());
        existing.setMaxDraftMeters(updated.getMaxDraftMeters());
        existing.setDefaultTonnage(updated.getDefaultTonnage());
        existing.setDefaultUnloadProduct(updated.getDefaultUnloadProduct());
        existing.setDefaultLoadProduct(updated.getDefaultLoadProduct());

        if (oldName != null && !oldName.equalsIgnoreCase(updated.getShipName())) {
            for (ShipScheduleEntity s : shipScheduleRepository.findByShipNameIgnoreCase(oldName)) {
                s.setShipName(updated.getShipName());
            }
        }
        return vesselRepository.save(existing);
    }

    public void deleteVessel(String imoCode) {
        if (!vesselRepository.existsById(imoCode)) {
            throw new ResourceNotFoundException("Navio não encontrado: " + imoCode);
        }
        vesselRepository.deleteById(imoCode);
    }

    // =========================================================================
    // CATÁLOGO DE CARGAS PORTUÁRIAS
    // =========================================================================
    @Transactional(readOnly = true)
    public List<PortCargoCatalogEntity> getAllPortCargos() {
        return cargoCatalogRepository.findAll();
    }

    public PortCargoCatalogEntity savePortCargo(PortCargoCatalogEntity cargo) {
        return cargoCatalogRepository.save(cargo);
    }

    public void deletePortCargo(String productCode) {
        if (!cargoCatalogRepository.existsById(productCode)) {
            throw new ResourceNotFoundException("Carga portuária não encontrada: " + productCode);
        }
        cargoCatalogRepository.deleteById(productCode);
    }

    // =========================================================================
    // TÁBUAS DE MARÉ (30 EM 30 MINUTOS)
    // =========================================================================
    @Transactional(readOnly = true)
    public List<TideTableSummaryDto> getAllTideTableSummaries() {
        return tideTableRepository.findAll().stream()
            .map(this::toTideSummaryDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<TideTableEntity> getAllTideTablesFull() {
        return tideTableRepository.findAll();
    }

    @Transactional(readOnly = true)
    public TideTableEntity getActiveTideTable() {
        return tideTableRepository.findFirstByActiveMonthTrue()
            .orElseThrow(() -> new ResourceNotFoundException("Nenhuma tábua de marés ativa encontrada."));
    }

    @Transactional(readOnly = true)
    public TideTableEntity getTideTableById(Long id) {
        return tideTableRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tábua de marés não encontrada: " + id));
    }

    public TideTableSummaryDto activateTideTable(Long id) {
        TideTableEntity target = getTideTableById(id);
        for (TideTableEntity t : tideTableRepository.findAll()) {
            t.setActiveMonth(t.getId().equals(id));
        }
        tideTableRepository.flush();
        ensureSchedulesRespectTideTable(target);
        return toTideSummaryDto(target);
    }

    public TideTableSummaryDto updateDayTideStatus(Long tideTableId, TideDayStatusUpdateRequest req) {
        TideTableEntity table = getTideTableById(tideTableId);
        int clampedDay = Math.max(1, Math.min(30, req.day()));
        List<TideMeasurementEntity> dayMeas = tideMeasurementRepository
            .findByTideTable_IdAndDayNumberOrderByFractionalDayAsc(table.getId(), clampedDay);
        for (TideMeasurementEntity m : dayMeas) {
            m.setHeightMeters(req.baseHeightMeters());
            m.setHighTide(req.highTide());
        }
        tideMeasurementRepository.saveAll(dayMeas);
        if (table.isActiveMonth()) {
            ensureSchedulesRespectTideTable(table);
        }
        return toTideSummaryDto(table);
    }

    public TideTableEntity parseAndSaveTideCsv(String monthKey, String monthLabel, String sourceName, InputStream is, boolean activate) throws IOException {
        if (activate) {
            for (TideTableEntity existing : tideTableRepository.findAll()) {
                existing.setActiveMonth(false);
            }
        }
        TideTableEntity table = tideTableRepository.findByMonthKey(monthKey)
            .orElseGet(() -> new TideTableEntity(monthKey, monthLabel, sourceName, activate));
        table.setMonthLabel(monthLabel);
        table.setSourceFileName(sourceName);
        table.setActiveMonth(activate);
        table.getMeasurements().clear();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.contains(";") ? line.split(";") : line.split(",");
                if (!headerSkipped && (parts[0].toLowerCase().contains("dia") || parts[0].toLowerCase().contains("data"))) {
                    headerSkipped = true;
                    continue;
                }
                if (parts.length < 3) continue;

                try {
                    int day = Integer.parseInt(parts[0].trim());
                    String timeStr = parts[1].trim();
                    double height = Double.parseDouble(parts[2].trim().replace(",", "."));
                    String statusStr = parts.length >= 4 ? parts[3].trim().toUpperCase() : (height >= 1.0 ? "ALTA" : "BAIXA");
                    boolean isHigh = statusStr.contains("ALTA") || statusStr.contains("HIGH") || (!statusStr.contains("BAIXA") && height >= 1.0);

                    String[] hm = timeStr.split(":");
                    int hour = Integer.parseInt(hm[0]);
                    int min = hm.length > 1 ? Integer.parseInt(hm[1]) : 0;
                    double fracDay = day + (hour * 60.0 + min) / 1440.0;

                    table.addMeasurement(new TideMeasurementEntity(day, timeStr, fracDay, height, isHigh));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        TideTableEntity saved = tideTableRepository.save(table);
        if (activate) {
            ensureSchedulesRespectTideTable(saved);
        }
        return saved;
    }

    public void ensureSchedulesRespectTideTable(TideTableEntity tideTable) {
        Set<Integer> lowTideDays = tideTable.computeLowTideDays();
        List<BerthEntity> berths = berthRepository.findAllByOrderByDisplayOrderAsc();
        for (BerthEntity berth : berths) {
            List<ShipScheduleEntity> currentShips = new ArrayList<>(berth.getSchedules());
            berth.getSchedules().clear();
            for (ShipScheduleEntity ship : currentShips) {
                double dur = Math.max(1.0, Math.round(ship.getDurationDays()));
                if (berth.isValidPeriod(ship.getStartDay(), ship.getEndDay(), null, lowTideDays)) {
                    berth.addScheduleInternal(ship);
                } else {
                    double[] slot = berth.findFirstAvailableSlot(dur, lowTideDays);
                    if (slot != null) {
                        ship.setStartDay(slot[0]);
                        ship.setEndDay(slot[1]);
                        berth.addScheduleInternal(ship);
                    }
                }
            }
        }
        berthRepository.saveAll(berths);
    }

    private Set<Integer> getActiveLowTideDays() {
        return tideTableRepository.findFirstByActiveMonthTrue()
            .map(TideTableEntity::computeLowTideDays)
            .orElse(Set.of());
    }

    private TideTableSummaryDto toTideSummaryDto(TideTableEntity t) {
        return new TideTableSummaryDto(
            t.getId(),
            t.getMonthKey(),
            t.getMonthLabel(),
            t.getSourceFileName(),
            t.isActiveMonth(),
            t.getMeasurements().size(),
            t.computeLowTideDays()
        );
    }
}
