package org.example.domain.port;

import jakarta.persistence.*;

@Entity
@Table(name = "registered_vessels")
public class RegisteredVesselEntity {

    @Id
    @Column(length = 40)
    private String imoCode;

    @Column(nullable = false)
    private String shipName;

    @Column(nullable = false)
    private String vesselClass;

    @Column(nullable = false, length = 32)
    private String maxDraftMeters;

    @Column(nullable = false)
    private int defaultTonnage;

    @Column(nullable = false)
    private String defaultUnloadProduct;

    @Column(nullable = false)
    private String defaultLoadProduct;

    public RegisteredVesselEntity() {}

    public RegisteredVesselEntity(
        String imoCode,
        String shipName,
        String vesselClass,
        String maxDraftMeters,
        int defaultTonnage,
        String defaultUnloadProduct,
        String defaultLoadProduct
    ) {
        this.imoCode = imoCode;
        this.shipName = shipName;
        this.vesselClass = vesselClass;
        this.maxDraftMeters = maxDraftMeters;
        this.defaultTonnage = defaultTonnage;
        this.defaultUnloadProduct = defaultUnloadProduct;
        this.defaultLoadProduct = defaultLoadProduct;
    }

    public String getImoCode() { return imoCode; }
    public void setImoCode(String imoCode) { this.imoCode = imoCode; }
    public String getShipName() { return shipName; }
    public void setShipName(String shipName) { this.shipName = shipName; }
    public String getVesselClass() { return vesselClass; }
    public void setVesselClass(String vesselClass) { this.vesselClass = vesselClass; }
    public String getMaxDraftMeters() { return maxDraftMeters; }
    public void setMaxDraftMeters(String maxDraftMeters) { this.maxDraftMeters = maxDraftMeters; }
    public int getDefaultTonnage() { return defaultTonnage; }
    public void setDefaultTonnage(int defaultTonnage) { this.defaultTonnage = defaultTonnage; }
    public String getDefaultUnloadProduct() { return defaultUnloadProduct; }
    public void setDefaultUnloadProduct(String defaultUnloadProduct) { this.defaultUnloadProduct = defaultUnloadProduct; }
    public String getDefaultLoadProduct() { return defaultLoadProduct; }
    public void setDefaultLoadProduct(String defaultLoadProduct) { this.defaultLoadProduct = defaultLoadProduct; }
}

