package org.example.domain.port;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "berths")
public class BerthEntity {

    @Id
    @Column(length = 64)
    private String id; // Ex: "SV-01", "CT-01", etc.

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String sectorName;

    @Column(nullable = false, length = 32)
    private String maxDraft;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CargoCategory category;

    @Column(nullable = false)
    private int displayOrder;

    @OneToMany(mappedBy = "berth", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("startDay ASC")
    private List<ShipScheduleEntity> schedules = new ArrayList<>();

    public BerthEntity() {}

    public BerthEntity(String id, String name, String sectorName, String maxDraft, CargoCategory category, int displayOrder) {
        this.id = id;
        this.name = name;
        this.sectorName = sectorName;
        this.maxDraft = maxDraft;
        this.category = category;
        this.displayOrder = displayOrder;
    }

    public ShipScheduleEntity findConflictingShip(double candidateStart, double candidateEnd, Long ignoreScheduleId) {
        for (ShipScheduleEntity other : schedules) {
            if (ignoreScheduleId != null && ignoreScheduleId.equals(other.getId())) {
                continue;
            }
            if (candidateStart < other.getEndDay() && candidateEnd > other.getStartDay()) {
                return other;
            }
        }
        return null;
    }

    public boolean hasOverlap(double candidateStart, double candidateEnd, Long ignoreScheduleId) {
        return findConflictingShip(candidateStart, candidateEnd, ignoreScheduleId) != null;
    }

    public boolean isValidPeriod(double candidateStart, double candidateEnd, Long ignoreScheduleId, Set<Integer> lowTideDays) {
        if (candidateStart < 1.0 || candidateEnd > 30.0 || candidateEnd <= candidateStart) {
            return false;
        }
        if (hasOverlap(candidateStart, candidateEnd, ignoreScheduleId)) {
            return false;
        }
        if (lowTideDays != null && !lowTideDays.isEmpty()) {
            int firstDay = (int) Math.floor(candidateStart);
            int lastDay = (int) Math.max(firstDay, Math.ceil(candidateEnd - 0.01));
            for (int d = firstDay; d <= lastDay; d++) {
                if (lowTideDays.contains(d)) {
                    return false;
                }
            }
        }
        return true;
    }

    public double[] findFirstAvailableSlot(double preferredDuration, Set<Integer> lowTideDays) {
        int pref = (int) Math.max(1, Math.round(preferredDuration));
        for (int len = pref; len >= 1; len--) {
            for (int start = 1; start <= 30 - len; start++) {
                double end = start + len;
                if (isValidPeriod(start, end, null, lowTideDays)) {
                    return new double[]{start, end};
                }
            }
        }
        return null;
    }

    public double getMinAllowedStartDay(Long ignoreScheduleId, double referenceStartDay, Set<Integer> lowTideDays) {
        double minBound = 1.0;
        for (ShipScheduleEntity other : schedules) {
            if (ignoreScheduleId != null && ignoreScheduleId.equals(other.getId())) continue;
            if (other.getEndDay() <= referenceStartDay) {
                minBound = Math.max(minBound, other.getEndDay());
            }
        }
        if (lowTideDays != null) {
            int refDay = (int) Math.floor(referenceStartDay);
            for (int d = refDay - 1; d >= 1; d--) {
                if (lowTideDays.contains(d)) {
                    minBound = Math.max(minBound, d + 1.0);
                    break;
                }
            }
        }
        return minBound;
    }

    public double getMaxAllowedEndDay(Long ignoreScheduleId, double referenceEndDay, Set<Integer> lowTideDays) {
        double maxBound = 30.0;
        for (ShipScheduleEntity other : schedules) {
            if (ignoreScheduleId != null && ignoreScheduleId.equals(other.getId())) continue;
            if (other.getStartDay() >= referenceEndDay) {
                maxBound = Math.min(maxBound, other.getStartDay());
            }
        }
        if (lowTideDays != null) {
            int refLastOccupiedDay = (int) Math.max(1, Math.ceil(referenceEndDay - 0.01));
            for (int d = refLastOccupiedDay; d <= 30; d++) {
                if (lowTideDays.contains(d)) {
                    maxBound = Math.min(maxBound, (double) d);
                    break;
                }
            }
        }
        return maxBound;
    }

    public void addScheduleInternal(ShipScheduleEntity schedule) {
        schedule.setBerth(this);
        this.schedules.add(schedule);
        this.schedules.sort(Comparator.comparingDouble(ShipScheduleEntity::getStartDay));
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSectorName() { return sectorName; }
    public void setSectorName(String sectorName) { this.sectorName = sectorName; }
    public String getMaxDraft() { return maxDraft; }
    public void setMaxDraft(String maxDraft) { this.maxDraft = maxDraft; }
    public CargoCategory getCategory() { return category; }
    public void setCategory(CargoCategory category) { this.category = category; }
    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }
    public List<ShipScheduleEntity> getSchedules() { return schedules; }
}

