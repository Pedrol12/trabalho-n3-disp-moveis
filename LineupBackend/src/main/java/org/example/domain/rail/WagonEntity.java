package org.example.domain.rail;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "wagons")
public class WagonEntity {

    @Id
    @Column(length = 64)
    private String wagonCode;

    @Column(nullable = false)
    private String product;

    @Column(nullable = false)
    private String capacity;

    @Column(nullable = false)
    private String originTerminal;

    @Column(nullable = false)
    private String destinationTerminal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locomotive_code")
    @JsonIgnore
    private LocomotiveEntity locomotive;

    public WagonEntity() {}

    public WagonEntity(
        String wagonCode,
        String product,
        String capacity,
        String originTerminal,
        String destinationTerminal
    ) {
        this.wagonCode = wagonCode;
        this.product = product;
        this.capacity = capacity;
        this.originTerminal = originTerminal;
        this.destinationTerminal = destinationTerminal;
    }

    public String getLocomotiveCode() {
        return locomotive != null ? locomotive.getLocomotiveCode() : null;
    }

    public String getWagonCode() { return wagonCode; }
    public void setWagonCode(String wagonCode) { this.wagonCode = wagonCode; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public String getCapacity() { return capacity; }
    public void setCapacity(String capacity) { this.capacity = capacity; }
    public String getOriginTerminal() { return originTerminal; }
    public void setOriginTerminal(String originTerminal) { this.originTerminal = originTerminal; }
    public String getDestinationTerminal() { return destinationTerminal; }
    public void setDestinationTerminal(String destinationTerminal) { this.destinationTerminal = destinationTerminal; }
    public LocomotiveEntity getLocomotive() { return locomotive; }
    public void setLocomotive(LocomotiveEntity locomotive) { this.locomotive = locomotive; }
}

