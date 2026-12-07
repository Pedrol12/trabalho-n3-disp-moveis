package org.example.domain.highway;

import jakarta.persistence.*;

@Entity
@Table(name = "registered_trucks")
public class RegisteredTruckEntity {

    @Id
    @Column(length = 40)
    private String truckCode;

    @Column(nullable = false)
    private String plateAndFleet;

    @Column(nullable = false)
    private String carrierName;

    @Column(nullable = false)
    private String truckConfigType;

    @Column(nullable = false)
    private double maxCapacityTons;

    @Column(nullable = false)
    private String defaultUnloadProduct;

    @Column(nullable = false)
    private String defaultLoadProduct;

    public RegisteredTruckEntity() {}

    public RegisteredTruckEntity(
        String truckCode,
        String plateAndFleet,
        String carrierName,
        String truckConfigType,
        double maxCapacityTons,
        String defaultUnloadProduct,
        String defaultLoadProduct
    ) {
        this.truckCode = truckCode;
        this.plateAndFleet = plateAndFleet;
        this.carrierName = carrierName;
        this.truckConfigType = truckConfigType;
        this.maxCapacityTons = maxCapacityTons;
        this.defaultUnloadProduct = defaultUnloadProduct;
        this.defaultLoadProduct = defaultLoadProduct;
    }

    public String getTruckCode() { return truckCode; }
    public void setTruckCode(String truckCode) { this.truckCode = truckCode; }
    public String getPlateAndFleet() { return plateAndFleet; }
    public void setPlateAndFleet(String plateAndFleet) { this.plateAndFleet = plateAndFleet; }
    public String getCarrierName() { return carrierName; }
    public void setCarrierName(String carrierName) { this.carrierName = carrierName; }
    public String getTruckConfigType() { return truckConfigType; }
    public void setTruckConfigType(String truckConfigType) { this.truckConfigType = truckConfigType; }
    public double getMaxCapacityTons() { return maxCapacityTons; }
    public void setMaxCapacityTons(double maxCapacityTons) { this.maxCapacityTons = maxCapacityTons; }
    public String getDefaultUnloadProduct() { return defaultUnloadProduct; }
    public void setDefaultUnloadProduct(String defaultUnloadProduct) { this.defaultUnloadProduct = defaultUnloadProduct; }
    public String getDefaultLoadProduct() { return defaultLoadProduct; }
    public void setDefaultLoadProduct(String defaultLoadProduct) { this.defaultLoadProduct = defaultLoadProduct; }
}

