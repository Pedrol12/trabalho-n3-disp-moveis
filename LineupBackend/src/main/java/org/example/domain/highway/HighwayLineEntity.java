package org.example.domain.highway;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Entity
@Table(name = "highway_lines")
public class HighwayLineEntity {

    @Id
    @Column(nullable = false)
    private Integer lineNumber; // 1 a 180+

    @Column(nullable = false, unique = true)
    private String lineCode;

    @Column(nullable = false)
    private String sectorName;

    @Column(nullable = false)
    private String cargoProfile;

    @Column(nullable = false, length = 16)
    private String sectorColorHex;

    @OneToMany(mappedBy = "highwayLine", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("startSlot ASC")
    private List<TruckScheduleEntity> trucks = new ArrayList<>();

    public HighwayLineEntity() {}

    public HighwayLineEntity(Integer lineNumber, String lineCode, String sectorName, String cargoProfile, String sectorColorHex) {
        this.lineNumber = lineNumber;
        this.lineCode = lineCode;
        this.sectorName = sectorName;
        this.cargoProfile = cargoProfile;
        this.sectorColorHex = sectorColorHex != null ? sectorColorHex : "#16a34a";
    }

    public TruckScheduleEntity findConflictingTruck(int candidateStart, int candidateEnd, String ignoreTruckId) {
        for (TruckScheduleEntity t : trucks) {
            if (ignoreTruckId != null && ignoreTruckId.equals(t.getTruckId())) {
                continue;
            }
            if (candidateStart < t.getEndSlot() && candidateEnd > t.getStartSlot()) {
                return t;
            }
        }
        return null;
    }

    public boolean hasOverlap(int candidateStart, int candidateEnd, String ignoreTruckId) {
        return findConflictingTruck(candidateStart, candidateEnd, ignoreTruckId) != null;
    }

    public boolean addTruckIfNoOverlap(TruckScheduleEntity truck) {
        if (hasOverlap(truck.getStartSlot(), truck.getEndSlot(), truck.getTruckId())) {
            return false;
        }
        truck.setHighwayLine(this);
        trucks.add(truck);
        trucks.sort(Comparator.comparingInt(TruckScheduleEntity::getStartSlot));
        return true;
    }

    public Integer getLineNumber() { return lineNumber; }
    public void setLineNumber(Integer lineNumber) { this.lineNumber = lineNumber; }
    public String getLineCode() { return lineCode; }
    public void setLineCode(String lineCode) { this.lineCode = lineCode; }
    public String getSectorName() { return sectorName; }
    public void setSectorName(String sectorName) { this.sectorName = sectorName; }
    public String getCargoProfile() { return cargoProfile; }
    public void setCargoProfile(String cargoProfile) { this.cargoProfile = cargoProfile; }
    public String getSectorColorHex() { return sectorColorHex; }
    public void setSectorColorHex(String sectorColorHex) { this.sectorColorHex = sectorColorHex; }
    public List<TruckScheduleEntity> getTrucks() { return trucks; }
}

