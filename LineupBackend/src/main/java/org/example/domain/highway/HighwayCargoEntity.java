package org.example.domain.highway;

import jakarta.persistence.*;

@Entity
@Table(name = "highway_cargos")
public class HighwayCargoEntity {

    @Id
    @Column(length = 40)
    private String cargoCode;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String operationDirection;

    @Column(nullable = false)
    private String equipmentType;

    @Column(nullable = false)
    private String defaultStayDuration;

    public HighwayCargoEntity() {}

    public HighwayCargoEntity(
        String cargoCode,
        String productName,
        String operationDirection,
        String equipmentType,
        String defaultStayDuration
    ) {
        this.cargoCode = cargoCode;
        this.productName = productName;
        this.operationDirection = operationDirection;
        this.equipmentType = equipmentType;
        this.defaultStayDuration = defaultStayDuration;
    }

    public String getCargoCode() { return cargoCode; }
    public void setCargoCode(String cargoCode) { this.cargoCode = cargoCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getOperationDirection() { return operationDirection; }
    public void setOperationDirection(String operationDirection) { this.operationDirection = operationDirection; }
    public String getEquipmentType() { return equipmentType; }
    public void setEquipmentType(String equipmentType) { this.equipmentType = equipmentType; }
    public String getDefaultStayDuration() { return defaultStayDuration; }
    public void setDefaultStayDuration(String defaultStayDuration) { this.defaultStayDuration = defaultStayDuration; }
}

