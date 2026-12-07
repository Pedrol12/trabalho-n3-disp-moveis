package org.example.domain.rail;

import jakarta.persistence.*;

@Entity
@Table(name = "wagon_allocations")
public class WagonAllocationEntity {

    @Id
    @Column(length = 40)
    private String allocationId;

    @Column(nullable = false)
    private String locomotiveCode;

    @Column(nullable = false, length = 40)
    private String positionOrder;

    @Column(nullable = false, length = 64)
    private String wagonCode;

    @Column(nullable = false)
    private String product;

    @Column(nullable = false)
    private String capacity;

    @Column(nullable = false)
    private String originTerminal;

    @Column(nullable = false)
    private String destinationTerminal;

    public WagonAllocationEntity() {}

    public WagonAllocationEntity(
        String allocationId,
        String locomotiveCode,
        String positionOrder,
        String wagonCode,
        String product,
        String capacity,
        String originTerminal,
        String destinationTerminal
    ) {
        this.allocationId = allocationId;
        this.locomotiveCode = locomotiveCode;
        this.positionOrder = positionOrder;
        this.wagonCode = wagonCode;
        this.product = product;
        this.capacity = capacity;
        this.originTerminal = originTerminal;
        this.destinationTerminal = destinationTerminal;
    }

    public String getAllocationId() { return allocationId; }
    public void setAllocationId(String allocationId) { this.allocationId = allocationId; }
    public String getLocomotiveCode() { return locomotiveCode; }
    public void setLocomotiveCode(String locomotiveCode) { this.locomotiveCode = locomotiveCode; }
    public String getPositionOrder() { return positionOrder; }
    public void setPositionOrder(String positionOrder) { this.positionOrder = positionOrder; }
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
}

