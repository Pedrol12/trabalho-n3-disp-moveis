package org.example.domain.rail;

import jakarta.persistence.*;

@Entity
@Table(name = "rail_terminal_branches")
public class RailTerminalBranchEntity {

    @Id
    @Column(length = 64)
    private String code;

    @Column(nullable = false)
    private String terminalName;

    @Column(nullable = false)
    private String region;

    @Column(nullable = false)
    private String hopperType;

    @Column(nullable = false)
    private String mainCommodity;

    @Column(nullable = false)
    private int capacityCarsPerDay;

    @Column(nullable = false)
    private boolean switchActive;

    @Column(nullable = false)
    private double loopAnglePosition;

    public RailTerminalBranchEntity() {}

    public RailTerminalBranchEntity(
        String code,
        String terminalName,
        String region,
        String hopperType,
        String mainCommodity,
        int capacityCarsPerDay,
        boolean switchActive,
        double loopAnglePosition
    ) {
        this.code = code;
        this.terminalName = terminalName;
        this.region = region;
        this.hopperType = hopperType;
        this.mainCommodity = mainCommodity;
        this.capacityCarsPerDay = capacityCarsPerDay;
        this.switchActive = switchActive;
        this.loopAnglePosition = loopAnglePosition;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTerminalName() { return terminalName; }
    public void setTerminalName(String terminalName) { this.terminalName = terminalName; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getHopperType() { return hopperType; }
    public void setHopperType(String hopperType) { this.hopperType = hopperType; }
    public String getMainCommodity() { return mainCommodity; }
    public void setMainCommodity(String mainCommodity) { this.mainCommodity = mainCommodity; }
    public int getCapacityCarsPerDay() { return capacityCarsPerDay; }
    public void setCapacityCarsPerDay(int capacityCarsPerDay) { this.capacityCarsPerDay = capacityCarsPerDay; }
    public boolean isSwitchActive() { return switchActive; }
    public void setSwitchActive(boolean switchActive) { this.switchActive = switchActive; }
    public double getLoopAnglePosition() { return loopAnglePosition; }
    public void setLoopAnglePosition(double loopAnglePosition) { this.loopAnglePosition = loopAnglePosition; }
}

