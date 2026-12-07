package org.example.domain.rail;

import jakarta.persistence.*;

@Entity
@Table(name = "rail_axis_yards")
public class RailAxisYardEntity {

    @Id
    @Column(length = 64)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String categoryType;

    @Column(nullable = false)
    private String concessionaire;

    @Column(nullable = false)
    private String maxTrainLengthKm;

    @Column(nullable = false)
    private int switchAmvCount;

    @Column(nullable = false)
    private String operationalStatus;

    public RailAxisYardEntity() {}

    public RailAxisYardEntity(
        String code,
        String name,
        String categoryType,
        String concessionaire,
        String maxTrainLengthKm,
        int switchAmvCount,
        String operationalStatus
    ) {
        this.code = code;
        this.name = name;
        this.categoryType = categoryType;
        this.concessionaire = concessionaire;
        this.maxTrainLengthKm = maxTrainLengthKm;
        this.switchAmvCount = switchAmvCount;
        this.operationalStatus = operationalStatus;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategoryType() { return categoryType; }
    public void setCategoryType(String categoryType) { this.categoryType = categoryType; }
    public String getConcessionaire() { return concessionaire; }
    public void setConcessionaire(String concessionaire) { this.concessionaire = concessionaire; }
    public String getMaxTrainLengthKm() { return maxTrainLengthKm; }
    public void setMaxTrainLengthKm(String maxTrainLengthKm) { this.maxTrainLengthKm = maxTrainLengthKm; }
    public int getSwitchAmvCount() { return switchAmvCount; }
    public void setSwitchAmvCount(int switchAmvCount) { this.switchAmvCount = switchAmvCount; }
    public String getOperationalStatus() { return operationalStatus; }
    public void setOperationalStatus(String operationalStatus) { this.operationalStatus = operationalStatus; }
}

