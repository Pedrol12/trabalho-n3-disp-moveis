package org.example.domain.port;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "tide_measurements", indexes = {
    @Index(name = "idx_tide_meas_table_day", columnList = "tide_table_id, dayNumber")
})
public class TideMeasurementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tide_table_id", nullable = false)
    @JsonIgnore
    private TideTableEntity tideTable;

    @Column(nullable = false)
    private int dayNumber; // 1 a 30

    @Column(nullable = false, length = 10)
    private String timeStr; // "00:00", "00:30", ..., "23:30"

    @Column(nullable = false)
    private double fractionalDay;

    @Column(nullable = false)
    private double heightMeters;

    @Column(nullable = false)
    private boolean highTide; // true = ALTA (liberado), false = BAIXA (bloqueado)

    public TideMeasurementEntity() {}

    public TideMeasurementEntity(int dayNumber, String timeStr, double fractionalDay, double heightMeters, boolean highTide) {
        this.dayNumber = dayNumber;
        this.timeStr = timeStr;
        this.fractionalDay = fractionalDay;
        this.heightMeters = heightMeters;
        this.highTide = highTide;
    }

    public Long getId() { return id; }
    public TideTableEntity getTideTable() { return tideTable; }
    public void setTideTable(TideTableEntity tideTable) { this.tideTable = tideTable; }
    public int getDayNumber() { return dayNumber; }
    public void setDayNumber(int dayNumber) { this.dayNumber = dayNumber; }
    public String getTimeStr() { return timeStr; }
    public void setTimeStr(String timeStr) { this.timeStr = timeStr; }
    public double getFractionalDay() { return fractionalDay; }
    public void setFractionalDay(double fractionalDay) { this.fractionalDay = fractionalDay; }
    public double getHeightMeters() { return heightMeters; }
    public void setHeightMeters(double heightMeters) { this.heightMeters = heightMeters; }
    public boolean isHighTide() { return highTide; }
    public void setHighTide(boolean highTide) { this.highTide = highTide; }
}

