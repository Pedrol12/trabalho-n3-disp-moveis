package org.example.domain.rail;

import jakarta.persistence.*;

@Entity
@Table(name = "locomotive_arrivals")
public class LocomotiveArrivalEntity {

    @Id
    @Column(length = 40)
    private String arrivalId;

    @Column(nullable = false)
    private String locomotiveCode;

    @Column(nullable = false)
    private String operatorAxis;

    @Column(nullable = false, length = 20)
    private String dateFormatted;

    @Column(nullable = false, length = 10)
    private String startTime;

    @Column(nullable = false, length = 10)
    private String endTime;

    @Column(nullable = false)
    private String product;

    @Column(nullable = false)
    private String wagonSummary;

    @Column(nullable = false)
    private String originTerminal;

    @Column(nullable = false)
    private String destinationTerminal;

    @Column(nullable = false)
    private String status;

    public LocomotiveArrivalEntity() {}

    public LocomotiveArrivalEntity(
        String arrivalId,
        String locomotiveCode,
        String operatorAxis,
        String dateFormatted,
        String startTime,
        String endTime,
        String product,
        String wagonSummary,
        String originTerminal,
        String destinationTerminal,
        String status
    ) {
        this.arrivalId = arrivalId;
        this.locomotiveCode = locomotiveCode;
        this.operatorAxis = operatorAxis;
        this.dateFormatted = dateFormatted;
        this.startTime = startTime;
        this.endTime = endTime;
        this.product = product;
        this.wagonSummary = wagonSummary;
        this.originTerminal = originTerminal;
        this.destinationTerminal = destinationTerminal;
        this.status = status;
    }

    public String getArrivalId() { return arrivalId; }
    public void setArrivalId(String arrivalId) { this.arrivalId = arrivalId; }
    public String getLocomotiveCode() { return locomotiveCode; }
    public void setLocomotiveCode(String locomotiveCode) { this.locomotiveCode = locomotiveCode; }
    public String getOperatorAxis() { return operatorAxis; }
    public void setOperatorAxis(String operatorAxis) { this.operatorAxis = operatorAxis; }
    public String getDateFormatted() { return dateFormatted; }
    public void setDateFormatted(String dateFormatted) { this.dateFormatted = dateFormatted; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public String getWagonSummary() { return wagonSummary; }
    public void setWagonSummary(String wagonSummary) { this.wagonSummary = wagonSummary; }
    public String getOriginTerminal() { return originTerminal; }
    public void setOriginTerminal(String originTerminal) { this.originTerminal = originTerminal; }
    public String getDestinationTerminal() { return destinationTerminal; }
    public void setDestinationTerminal(String destinationTerminal) { this.destinationTerminal = destinationTerminal; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

