package org.example.domain.highway;

import jakarta.persistence.*;

@Entity
@Table(name = "highway_sectors")
public class HighwaySectorEntity {

    @Id
    @Column(length = 40)
    private String sectorCode;

    @Column(nullable = false)
    private String sectorName;

    @Column(nullable = false)
    private String accessHighway;

    @Column(nullable = false)
    private String vehicleProfile;

    @Column(nullable = false)
    private int gateCount;

    @Column(nullable = false, length = 16)
    private String colorHex;

    @Column(nullable = false)
    private String operationalStatus;

    public HighwaySectorEntity() {}

    public HighwaySectorEntity(
        String sectorCode,
        String sectorName,
        String accessHighway,
        String vehicleProfile,
        int gateCount,
        String colorHex,
        String operationalStatus
    ) {
        this.sectorCode = sectorCode;
        this.sectorName = sectorName;
        this.accessHighway = accessHighway;
        this.vehicleProfile = vehicleProfile;
        this.gateCount = gateCount;
        this.colorHex = colorHex;
        this.operationalStatus = operationalStatus;
    }

    public String getSectorCode() { return sectorCode; }
    public void setSectorCode(String sectorCode) { this.sectorCode = sectorCode; }
    public String getSectorName() { return sectorName; }
    public void setSectorName(String sectorName) { this.sectorName = sectorName; }
    public String getAccessHighway() { return accessHighway; }
    public void setAccessHighway(String accessHighway) { this.accessHighway = accessHighway; }
    public String getVehicleProfile() { return vehicleProfile; }
    public void setVehicleProfile(String vehicleProfile) { this.vehicleProfile = vehicleProfile; }
    public int getGateCount() { return gateCount; }
    public void setGateCount(int gateCount) { this.gateCount = gateCount; }
    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }
    public String getOperationalStatus() { return operationalStatus; }
    public void setOperationalStatus(String operationalStatus) { this.operationalStatus = operationalStatus; }
}

