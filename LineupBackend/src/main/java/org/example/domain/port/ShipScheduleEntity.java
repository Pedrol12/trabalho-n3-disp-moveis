package org.example.domain.port;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "ship_schedules")
public class ShipScheduleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "berth_id", nullable = false)
    @JsonIgnore
    private BerthEntity berth;

    @Column(nullable = false)
    private String shipName;

    @Column(nullable = false)
    private String unloadingProduct;

    @Column(nullable = false)
    private String loadingProduct;

    @Column(nullable = false)
    private int tonnage;

    @Column(nullable = false)
    private double startDay;

    @Column(nullable = false)
    private double endDay;

    @Column(nullable = false, length = 16)
    private String stripeColorHex;

    @Column(nullable = false, length = 40)
    private String status;

    public ShipScheduleEntity() {}

    public ShipScheduleEntity(
        String shipName,
        String unloadingProduct,
        String loadingProduct,
        int tonnage,
        double startDay,
        double endDay,
        String stripeColorHex,
        String status
    ) {
        this.shipName = shipName;
        this.unloadingProduct = (unloadingProduct == null || unloadingProduct.isBlank()) ? "Nenhum (Lastro)" : unloadingProduct;
        this.loadingProduct = (loadingProduct == null || loadingProduct.isBlank()) ? "Nenhum" : loadingProduct;
        this.tonnage = tonnage;
        this.startDay = startDay;
        this.endDay = endDay;
        this.stripeColorHex = stripeColorHex != null ? stripeColorHex : "#0284c7";
        this.status = status != null ? status : "Programado";
    }

    public String getCargoTypeSummary() {
        return "⬇ Descarga: " + unloadingProduct + "  |  ⬆ Carga: " + loadingProduct;
    }

    public double getDurationDays() {
        return endDay - startDay;
    }

    public String getBerthId() {
        return berth != null ? berth.getId() : null;
    }

    public String getBerthName() {
        return berth != null ? berth.getName() : null;
    }

    public Long getId() { return id; }
    public BerthEntity getBerth() { return berth; }
    public void setBerth(BerthEntity berth) { this.berth = berth; }
    public String getShipName() { return shipName; }
    public void setShipName(String shipName) { this.shipName = shipName; }
    public String getUnloadingProduct() { return unloadingProduct; }
    public void setUnloadingProduct(String unloadingProduct) {
        this.unloadingProduct = (unloadingProduct == null || unloadingProduct.isBlank()) ? "Nenhum (Lastro)" : unloadingProduct;
    }
    public String getLoadingProduct() { return loadingProduct; }
    public void setLoadingProduct(String loadingProduct) {
        this.loadingProduct = (loadingProduct == null || loadingProduct.isBlank()) ? "Nenhum" : loadingProduct;
    }
    public int getTonnage() { return tonnage; }
    public void setTonnage(int tonnage) { this.tonnage = tonnage; }
    public double getStartDay() { return startDay; }
    public void setStartDay(double startDay) { this.startDay = Math.max(1.0, Math.min(30.0, startDay)); }
    public double getEndDay() { return endDay; }
    public void setEndDay(double endDay) { this.endDay = Math.max(this.startDay + 0.5, Math.min(31.0, endDay)); }
    public String getStripeColorHex() { return stripeColorHex; }
    public void setStripeColorHex(String stripeColorHex) { this.stripeColorHex = stripeColorHex; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

