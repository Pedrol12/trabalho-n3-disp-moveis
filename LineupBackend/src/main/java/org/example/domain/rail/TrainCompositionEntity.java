package org.example.domain.rail;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "train_compositions")
public class TrainCompositionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String prefix;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TrunkAxis trunkAxis;

    @Column(nullable = false)
    private String originState;

    @Column(nullable = false)
    private String destinationTerminal;

    @Column(nullable = false)
    private String commodity;

    @Column(nullable = false)
    private int wagonCount;

    @Column(nullable = false)
    private double lengthKm;

    @Column(nullable = false)
    private int tonnage;

    @Column(nullable = false)
    private LocalDate scheduledDate;

    @Column(nullable = false)
    private int arrivalHour; // 0 a 23

    @Column(nullable = false)
    private int durationHours; // Ex: 4h

    @Column(nullable = false, length = 16)
    private String trainColorHex;

    public TrainCompositionEntity() {}

    public TrainCompositionEntity(
        String prefix,
        TrunkAxis trunkAxis,
        String originState,
        String destinationTerminal,
        String commodity,
        int wagonCount,
        double lengthKm,
        int tonnage,
        LocalDate scheduledDate,
        int arrivalHour,
        int durationHours,
        String trainColorHex
    ) {
        this.prefix = prefix;
        this.trunkAxis = trunkAxis;
        this.originState = originState;
        this.destinationTerminal = destinationTerminal;
        this.commodity = commodity;
        this.wagonCount = wagonCount;
        this.lengthKm = lengthKm;
        this.tonnage = tonnage;
        this.scheduledDate = scheduledDate;
        this.arrivalHour = Math.max(0, Math.min(23, arrivalHour));
        this.durationHours = Math.max(2, Math.min(8, durationHours));
        this.trainColorHex = trainColorHex != null ? trainColorHex : "#0284c7";
    }

    public int getDepartureHour() {
        return Math.min(24, arrivalHour + durationHours);
    }

    public String getScheduleWindowFormatted() {
        return String.format("%02d:00 às %02d:00", arrivalHour, getDepartureHour());
    }

    public boolean isOccupyingPeraAt(int queryHour) {
        return queryHour >= arrivalHour && queryHour < (arrivalHour + durationHours);
    }

    public boolean isApproachingAt(int queryHour) {
        return queryHour >= (arrivalHour - 2) && queryHour < arrivalHour;
    }

    public double getLoopProgressAtHour(int queryHour) {
        if (!isOccupyingPeraAt(queryHour)) {
            return -1.0;
        }
        int elapsedHours = queryHour - arrivalHour;
        double step = (elapsedHours + 0.5) / durationHours;
        return Math.max(0.08, Math.min(0.94, step));
    }

    public boolean isLoadedAtHour(int queryHour) {
        double prog = getLoopProgressAtHour(queryHour);
        if (prog < 0) return queryHour < arrivalHour;
        return prog < 0.62;
    }

    public String getStatusAtHour(int queryHour) {
        if (queryHour < arrivalHour - 2) {
            return String.format("Programado para chegar às %02d:00", arrivalHour);
        } else if (queryHour < arrivalHour) {
            int diff = arrivalHour - queryHour;
            return String.format("Descendo a Serra / Pátio FIPS (Chegada em %dh — às %02d:00)", diff, arrivalHour);
        } else if (isOccupyingPeraAt(queryHour)) {
            int stepHour = (queryHour - arrivalHour) + 1;
            double prog = getLoopProgressAtHour(queryHour);
            if (prog < 0.25) {
                return String.format("OCUPANDO A PERA (%dh/%dh) — Entrando em Via Única (Trem Cheio)", stepHour, durationHours);
            } else if (prog < 0.62) {
                return String.format("OCUPANDO A PERA (%dh/%dh) — Descarregando na Moega (%s)", stepHour, durationHours, destinationTerminal);
            } else if (prog < 0.80) {
                return String.format("OCUPANDO A PERA (%dh/%dh) — Contornando o Balão (Vagões Vazios)", stepHour, durationHours);
            } else {
                return String.format("OCUPANDO A PERA (%dh/%dh) — Saindo pela Linha de Escoamento (Vazio)", stepHour, durationHours);
            }
        } else {
            return String.format("Concluído — Descarregou e escoou às %02d:00", getDepartureHour());
        }
    }

    public Long getId() { return id; }
    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }
    public TrunkAxis getTrunkAxis() { return trunkAxis; }
    public void setTrunkAxis(TrunkAxis trunkAxis) { this.trunkAxis = trunkAxis; }
    public String getOriginState() { return originState; }
    public void setOriginState(String originState) { this.originState = originState; }
    public String getDestinationTerminal() { return destinationTerminal; }
    public void setDestinationTerminal(String destinationTerminal) { this.destinationTerminal = destinationTerminal; }
    public String getCommodity() { return commodity; }
    public void setCommodity(String commodity) { this.commodity = commodity; }
    public int getWagonCount() { return wagonCount; }
    public void setWagonCount(int wagonCount) { this.wagonCount = wagonCount; }
    public double getLengthKm() { return lengthKm; }
    public void setLengthKm(double lengthKm) { this.lengthKm = lengthKm; }
    public int getTonnage() { return tonnage; }
    public void setTonnage(int tonnage) { this.tonnage = tonnage; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDate scheduledDate) { this.scheduledDate = scheduledDate; }
    public int getArrivalHour() { return arrivalHour; }
    public void setArrivalHour(int arrivalHour) { this.arrivalHour = arrivalHour; }
    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
    public String getTrainColorHex() { return trainColorHex; }
    public void setTrainColorHex(String trainColorHex) { this.trainColorHex = trainColorHex; }
}

