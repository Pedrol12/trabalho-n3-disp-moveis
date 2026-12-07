package org.example.domain.port;

import jakarta.persistence.*;

@Entity
@Table(name = "port_cargo_catalog")
public class PortCargoCatalogEntity {

    @Id
    @Column(length = 40)
    private String productCode;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String operationDirection; // "⬇ Descarga", "⬆ Carga" ou "⬇⬆ Descarga & Carga"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CargoCategory cargoProfile;

    @Column(nullable = false, length = 64)
    private String averageRateTonsDay;

    public PortCargoCatalogEntity() {}

    public PortCargoCatalogEntity(
        String productCode,
        String productName,
        String operationDirection,
        CargoCategory cargoProfile,
        String averageRateTonsDay
    ) {
        this.productCode = productCode;
        this.productName = productName;
        this.operationDirection = operationDirection;
        this.cargoProfile = cargoProfile;
        this.averageRateTonsDay = averageRateTonsDay;
    }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getOperationDirection() { return operationDirection; }
    public void setOperationDirection(String operationDirection) { this.operationDirection = operationDirection; }
    public CargoCategory getCargoProfile() { return cargoProfile; }
    public void setCargoProfile(CargoCategory cargoProfile) { this.cargoProfile = cargoProfile; }
    public String getAverageRateTonsDay() { return averageRateTonsDay; }
    public void setAverageRateTonsDay(String averageRateTonsDay) { this.averageRateTonsDay = averageRateTonsDay; }
}

