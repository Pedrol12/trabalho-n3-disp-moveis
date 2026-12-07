package org.example.service;

import org.example.domain.highway.*;
import org.example.dto.HighwayDtos.*;
import org.example.exception.BusinessRuleException;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.highway.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class HighwayService {

    private final HighwaySectorRepository sectorRepository;
    private final HighwayCargoRepository cargoRepository;
    private final RegisteredTruckRepository truckRepository;
    private final HighwayLineRepository lineRepository;
    private final TruckScheduleRepository scheduleRepository;

    public HighwayService(
        HighwaySectorRepository sectorRepository,
        HighwayCargoRepository cargoRepository,
        RegisteredTruckRepository truckRepository,
        HighwayLineRepository lineRepository,
        TruckScheduleRepository scheduleRepository
    ) {
        this.sectorRepository = sectorRepository;
        this.cargoRepository = cargoRepository;
        this.truckRepository = truckRepository;
        this.lineRepository = lineRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Transactional(readOnly = true)
    public HighwayGanttSummaryDto getGanttSummary() {
        return new HighwayGanttSummaryDto(
            (int) lineRepository.count(),
            (int) sectorRepository.count(),
            scheduleRepository.count(),
            HighwayTimeSlots.TOTAL_SLOTS_MONTH,
            HighwayTimeSlots.SLOTS_PER_DAY,
            15
        );
    }

    // =========================================================================
    // DOCAS & GATES RODOVIÁRIOS (180 LINHAS DO GANTT)
    // =========================================================================
    @Transactional(readOnly = true)
    public List<HighwayLineWithTrucksDto> getLines(String sectorName, Integer fromLine, Integer toLine, boolean includeTrucks) {
        List<HighwayLineEntity> lines = (sectorName != null && !sectorName.isBlank())
            ? lineRepository.findBySectorNameIgnoreCaseOrderByLineNumberAsc(sectorName)
            : lineRepository.findAllByOrderByLineNumberAsc();

        return lines.stream()
            .filter(l -> (fromLine == null || l.getLineNumber() >= fromLine)
                      && (toLine == null || l.getLineNumber() <= toLine))
            .map(l -> new HighwayLineWithTrucksDto(
                l.getLineNumber(),
                l.getLineCode(),
                l.getSectorName(),
                l.getCargoProfile(),
                l.getSectorColorHex(),
                l.getTrucks().size(),
                includeTrucks ? List.copyOf(l.getTrucks()) : List.of()
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public HighwayLineWithTrucksDto getLineByNumber(Integer lineNumber) {
        HighwayLineEntity l = lineRepository.findById(lineNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Doca/Linha rodoviária não encontrada: #" + lineNumber));
        return new HighwayLineWithTrucksDto(
            l.getLineNumber(),
            l.getLineCode(),
            l.getSectorName(),
            l.getCargoProfile(),
            l.getSectorColorHex(),
            l.getTrucks().size(),
            List.copyOf(l.getTrucks())
        );
    }

    public HighwayLineEntity createLine(HighwayLineRequest req) {
        int nextNum = (req.lineNumber() != null && req.lineNumber() > 0)
            ? req.lineNumber()
            : lineRepository.findAllByOrderByLineNumberAsc().stream()
                .mapToInt(HighwayLineEntity::getLineNumber)
                .max()
                .orElse(0) + 1;
        if (lineRepository.existsById(nextNum)) {
            throw new BusinessRuleException("Já existe uma linha/doca rodoviária com o número #" + nextNum);
        }
        HighwayLineEntity entity = new HighwayLineEntity(
            nextNum,
            req.lineCode().trim(),
            req.sectorName().trim(),
            req.cargoProfile().trim(),
            req.sectorColorHex() != null ? req.sectorColorHex().trim() : "#16a34a"
        );
        return lineRepository.save(entity);
    }

    public HighwayLineEntity updateLine(Integer lineNumber, HighwayLineRequest req) {
        HighwayLineEntity entity = lineRepository.findById(lineNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Doca/Linha rodoviária não encontrada: #" + lineNumber));
        entity.setLineCode(req.lineCode().trim());
        entity.setSectorName(req.sectorName().trim());
        entity.setCargoProfile(req.cargoProfile().trim());
        if (req.sectorColorHex() != null && !req.sectorColorHex().isBlank()) {
            entity.setSectorColorHex(req.sectorColorHex().trim());
        }
        return lineRepository.save(entity);
    }

    public void deleteLine(Integer lineNumber) {
        if (!lineRepository.existsById(lineNumber)) {
            throw new ResourceNotFoundException("Doca/Linha rodoviária não encontrada: #" + lineNumber);
        }
        lineRepository.deleteById(lineNumber);
    }

    // =========================================================================
    // AGENDAMENTOS DE CAMINHÕES (INTERVALOS DE 15 MINUTOS)
    // =========================================================================
    @Transactional(readOnly = true)
    public List<TruckScheduleEntity> getTruckSchedules(Integer lineNumber, int limit) {
        if (lineNumber != null) {
            return scheduleRepository.findByHighwayLine_LineNumberOrderByStartSlotAsc(lineNumber);
        }
        int safeLimit = Math.max(1, Math.min(2000, limit));
        return scheduleRepository.findAll().stream()
            .limit(safeLimit)
            .toList();
    }

    public TruckScheduleEntity createTruckSchedule(TruckScheduleRequest req) {
        HighwayLineEntity line = lineRepository.findById(req.lineNumber())
            .orElseThrow(() -> new ResourceNotFoundException("Doca/Linha rodoviária não encontrada: #" + req.lineNumber()));

        int startSlot = resolveStartSlot(req);
        int endSlot = resolveEndSlot(req, startSlot);
        validateTruckWindow(line, startSlot, endSlot, null);

        String truckId = (req.truckId() != null && !req.truckId().isBlank())
            ? req.truckId().trim()
            : String.format("CAM-%03d-%d", line.getLineNumber(), System.currentTimeMillis() % 100000);

        TruckScheduleEntity schedule = new TruckScheduleEntity(
            truckId,
            req.plateAndFleet().trim(),
            req.carrierName().trim(),
            req.unloadingProduct().trim(),
            req.loadingProduct().trim(),
            req.tonnage() > 0 ? req.tonnage() : 74.0,
            startSlot,
            endSlot,
            req.colorHex() != null && !req.colorHex().isBlank() ? req.colorHex().trim() : line.getSectorColorHex()
        );
        line.addTruckIfNoOverlap(schedule);
        return scheduleRepository.save(schedule);
    }

    public TruckScheduleEntity updateTruckSchedule(String truckId, TruckScheduleRequest req) {
        TruckScheduleEntity existing = scheduleRepository.findById(truckId)
            .orElseThrow(() -> new ResourceNotFoundException("Agendamento de caminhão não encontrado: " + truckId));

        HighwayLineEntity targetLine = lineRepository.findById(req.lineNumber())
            .orElseThrow(() -> new ResourceNotFoundException("Doca/Linha rodoviária não encontrada: #" + req.lineNumber()));

        int startSlot = resolveStartSlot(req);
        int endSlot = resolveEndSlot(req, startSlot);
        validateTruckWindow(targetLine, startSlot, endSlot, truckId);

        HighwayLineEntity currentLine = existing.getHighwayLine();
        if (!currentLine.getLineNumber().equals(targetLine.getLineNumber())) {
            currentLine.getTrucks().remove(existing);
            existing.setHighwayLine(targetLine);
            targetLine.getTrucks().add(existing);
        }

        existing.setPlateAndFleet(req.plateAndFleet().trim());
        existing.setCarrierName(req.carrierName().trim());
        existing.setUnloadingProduct(req.unloadingProduct().trim());
        existing.setLoadingProduct(req.loadingProduct().trim());
        if (req.tonnage() > 0) existing.setTonnage(req.tonnage());
        existing.setStartSlot(startSlot);
        existing.setEndSlot(endSlot);
        if (req.colorHex() != null && !req.colorHex().isBlank()) {
            existing.setColorHex(req.colorHex().trim());
        }
        targetLine.getTrucks().sort(Comparator.comparingInt(TruckScheduleEntity::getStartSlot));
        return scheduleRepository.save(existing);
    }

    public void deleteTruckSchedule(String truckId) {
        TruckScheduleEntity existing = scheduleRepository.findById(truckId)
            .orElseThrow(() -> new ResourceNotFoundException("Agendamento de caminhão não encontrado: " + truckId));
        if (existing.getHighwayLine() != null) {
            existing.getHighwayLine().getTrucks().remove(existing);
        }
        scheduleRepository.delete(existing);
    }

    private int resolveStartSlot(TruckScheduleRequest req) {
        if (req.startSlot() != null) {
            return req.startSlot();
        }
        if (req.startDay() != null && req.startHour() != null) {
            int min = req.startMinute() != null ? req.startMinute() : 0;
            return HighwayTimeSlots.toSlotIndex(req.startDay(), req.startHour(), min);
        }
        throw new IllegalArgumentException("Informe startSlot ou (startDay, startHour, startMinute).");
    }

    private int resolveEndSlot(TruckScheduleRequest req, int startSlot) {
        if (req.endSlot() != null) {
            return req.endSlot();
        }
        if (req.endDay() != null && req.endHour() != null) {
            int min = req.endMinute() != null ? req.endMinute() : 0;
            return HighwayTimeSlots.toSlotIndex(req.endDay(), req.endHour(), min);
        }
        return startSlot + 12; // Padrão 3h (12 slots de 15m)
    }

    private void validateTruckWindow(HighwayLineEntity line, int startSlot, int endSlot, String ignoreTruckId) {
        if (startSlot < 0 || endSlot > HighwayTimeSlots.TOTAL_SLOTS_MONTH || endSlot <= startSlot) {
            throw new BusinessRuleException("Janela de 15 minutos inválida: o horário de saída deve ser posterior ao de chegada dentro dos 30 dias.");
        }
        TruckScheduleEntity conflict = line.findConflictingTruck(startSlot, endSlot, ignoreTruckId);
        if (conflict != null) {
            throw new BusinessRuleException(String.format(
                "Colisão detectada na %s com o caminhão '%s' (%s).",
                line.getLineCode(), conflict.getPlateAndFleet(), conflict.getWindowFormatted()
            ));
        }
    }

    // =========================================================================
    // SETORES & ECOPÁTIOS, CAMINHÕES/FROTAS & CARGAS RODOVIÁRIAS
    // =========================================================================
    @Transactional(readOnly = true)
    public List<HighwaySectorEntity> getAllSectors() {
        return sectorRepository.findAll();
    }

    public HighwaySectorEntity saveSector(HighwaySectorEntity sector) {
        if (sectorRepository.existsById(sector.getSectorCode())) {
            HighwaySectorEntity existing = sectorRepository.findById(sector.getSectorCode()).orElseThrow();
            String oldName = existing.getSectorName();
            if (!oldName.equalsIgnoreCase(sector.getSectorName())) {
                for (HighwayLineEntity line : lineRepository.findBySectorNameIgnoreCaseOrderByLineNumberAsc(oldName)) {
                    line.setSectorName(sector.getSectorName());
                    line.setCargoProfile(sector.getVehicleProfile());
                }
            }
        }
        return sectorRepository.save(sector);
    }

    public void deleteSector(String sectorCode) {
        if (!sectorRepository.existsById(sectorCode)) {
            throw new ResourceNotFoundException("Setor rodoviário não encontrado: " + sectorCode);
        }
        sectorRepository.deleteById(sectorCode);
    }

    @Transactional(readOnly = true)
    public List<RegisteredTruckEntity> getAllRegisteredTrucks() {
        return truckRepository.findAll();
    }

    public RegisteredTruckEntity saveRegisteredTruck(RegisteredTruckEntity truck) {
        if (truckRepository.existsById(truck.getTruckCode())) {
            RegisteredTruckEntity existing = truckRepository.findById(truck.getTruckCode()).orElseThrow();
            String oldPlate = existing.getPlateAndFleet();
            if (!oldPlate.equalsIgnoreCase(truck.getPlateAndFleet())) {
                for (TruckScheduleEntity s : scheduleRepository.findByPlateAndFleetIgnoreCase(oldPlate)) {
                    s.setPlateAndFleet(truck.getPlateAndFleet());
                    s.setCarrierName(truck.getCarrierName());
                }
            }
        }
        return truckRepository.save(truck);
    }

    public void deleteRegisteredTruck(String truckCode) {
        if (!truckRepository.existsById(truckCode)) {
            throw new ResourceNotFoundException("Caminhão não encontrado no catálogo: " + truckCode);
        }
        truckRepository.deleteById(truckCode);
    }

    @Transactional(readOnly = true)
    public List<HighwayCargoEntity> getAllHighwayCargos() {
        return cargoRepository.findAll();
    }

    public HighwayCargoEntity saveHighwayCargo(HighwayCargoEntity cargo) {
        return cargoRepository.save(cargo);
    }

    public void deleteHighwayCargo(String cargoCode) {
        if (!cargoRepository.existsById(cargoCode)) {
            throw new ResourceNotFoundException("Carga rodoviária não encontrada: " + cargoCode);
        }
        cargoRepository.deleteById(cargoCode);
    }
}
