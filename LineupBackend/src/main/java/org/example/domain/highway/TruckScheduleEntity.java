package org.example.domain.highway;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "truck_schedules", indexes = {
    @Index(name = "idx_truck_sched_line", columnList = "line_number, startSlot")
})
public class TruckScheduleEntity {

    @Id
    @Column(length = 40)
    private String truckId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "line_number", nullable = false)
    @JsonIgnore
    private HighwayLineEntity highwayLine;

    @Column(nullable = false)
    private String plateAndFleet;

    @Column(nullable = false)
    private String carrierName;

    @Column(nullable = false)
    private String unloadingProduct;

    @Column(nullable = false)
    private String loadingProduct;

    @Column(nullable = false)
    private double tonnage;

    @Column(nullable = false)
    private int startSlot; // [0..2879]

    @Column(nullable = false)
    private int endSlot;   // [startSlot+1..2880]

    @Column(nullable = false, length = 16)
    private String colorHex;

    public TruckScheduleEntity() {}

    public TruckScheduleEntity(
        String truckId,
        String plateAndFleet,
        String carrierName,
        String unloadingProduct,
        String loadingProduct,
        double tonnage,
        int startSlot,
        int endSlot,
        String colorHex
    ) {
        this.truckId = truckId;
        this.plateAndFleet = plateAndFleet;
        this.carrierName = carrierName;
        this.unloadingProduct = unloadingProduct;
        this.loadingProduct = loadingProduct;
        this.tonnage = tonnage;
        this.startSlot = Math.max(0, Math.min(HighwayTimeSlots.TOTAL_SLOTS_MONTH - 1, startSlot));
        this.endSlot = Math.max(this.startSlot + 1, Math.min(HighwayTimeSlots.TOTAL_SLOTS_MONTH, endSlot));
        this.colorHex = colorHex != null ? colorHex : "#0284c7";
    }

    public int getDurationSlots() {
        return Math.max(1, endSlot - startSlot);
    }

    public String getWindowFormatted() {
        return HighwayTimeSlots.formatSlotTimestamp(startSlot) + " → " + HighwayTimeSlots.formatSlotTimestamp(endSlot)
            + " (" + HighwayTimeSlots.formatDuration(getDurationSlots()) + ")";
    }

    public Integer getLineNumber() {
        return highwayLine != null ? highwayLine.getLineNumber() : null;
    }

    public String getLineCode() {
        return highwayLine != null ? highwayLine.getLineCode() : null;
    }

    public String getTruckId() { return truckId; }
    public void setTruckId(String truckId) { this.truckId = truckId; }
    public HighwayLineEntity getHighwayLine() { return highwayLine; }
    public void setHighwayLine(HighwayLineEntity highwayLine) { this.highwayLine = highwayLine; }
    public String getPlateAndFleet() { return plateAndFleet; }
    public void setPlateAndFleet(String plateAndFleet) { this.plateAndFleet = plateAndFleet; }
    public String getCarrierName() { return carrierName; }
    public void setCarrierName(String carrierName) { this.carrierName = carrierName; }
    public String getUnloadingProduct() { return unloadingProduct; }
    public void setUnloadingProduct(String unloadingProduct) { this.unloadingProduct = unloadingProduct; }
    public String getLoadingProduct() { return loadingProduct; }
    public void setLoadingProduct(String loadingProduct) { this.loadingProduct = loadingProduct; }
    public double getTonnage() { return tonnage; }
    public void setTonnage(double tonnage) { this.tonnage = tonnage; }
    public int getStartSlot() { return startSlot; }
    public void setStartSlot(int startSlot) { this.startSlot = startSlot; }
    public int getEndSlot() { return endSlot; }
    public void setEndSlot(int endSlot) { this.endSlot = endSlot; }
    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }
}

