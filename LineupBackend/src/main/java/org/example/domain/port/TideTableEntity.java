package org.example.domain.port;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Entity
@Table(name = "tide_tables")
public class TideTableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String monthKey; // Ex: "Novembro / 2026 (30 Dias)"

    @Column(nullable = false)
    private String monthLabel; // Ex: "Novembro / 2026"

    @Column(nullable = false)
    private String sourceFileName;

    @Column(nullable = false)
    private boolean activeMonth;

    @OneToMany(mappedBy = "tideTable", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("fractionalDay ASC")
    private List<TideMeasurementEntity> measurements = new ArrayList<>();

    public TideTableEntity() {}

    public TideTableEntity(String monthKey, String monthLabel, String sourceFileName, boolean activeMonth) {
        this.monthKey = monthKey;
        this.monthLabel = monthLabel;
        this.sourceFileName = sourceFileName;
        this.activeMonth = activeMonth;
    }

    public void addMeasurement(TideMeasurementEntity m) {
        m.setTideTable(this);
        this.measurements.add(m);
    }

    public Set<Integer> computeLowTideDays() {
        Set<Integer> lowDays = new TreeSet<>();
        for (TideMeasurementEntity m : measurements) {
            if (!m.isHighTide()) {
                lowDays.add(m.getDayNumber());
            }
        }
        return lowDays;
    }

    public boolean isDayLowTide(int day) {
        return computeLowTideDays().contains(day);
    }

    public int findFirstLowTideDayInRange(double startDay, double endDay) {
        Set<Integer> lowDays = computeLowTideDays();
        int firstDay = (int) Math.floor(startDay);
        int lastDay = (int) Math.max(firstDay, Math.ceil(endDay - 0.01));
        for (int d = firstDay; d <= lastDay; d++) {
            if (lowDays.contains(d)) {
                return d;
            }
        }
        return -1;
    }

    public Long getId() { return id; }
    public String getMonthKey() { return monthKey; }
    public void setMonthKey(String monthKey) { this.monthKey = monthKey; }
    public String getMonthLabel() { return monthLabel; }
    public void setMonthLabel(String monthLabel) { this.monthLabel = monthLabel; }
    public String getSourceFileName() { return sourceFileName; }
    public void setSourceFileName(String sourceFileName) { this.sourceFileName = sourceFileName; }
    public boolean isActiveMonth() { return activeMonth; }
    public void setActiveMonth(boolean activeMonth) { this.activeMonth = activeMonth; }
    public List<TideMeasurementEntity> getMeasurements() { return measurements; }
}

