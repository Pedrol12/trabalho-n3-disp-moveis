package org.example.domain.rail;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "locomotives")
public class LocomotiveEntity {

    @Id
    @Column(length = 80)
    private String locomotiveCode;

    @Column(nullable = false)
    private String modelPower;

    @Column(nullable = false)
    private String operatorAxis;

    @OneToMany(mappedBy = "locomotive", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<WagonEntity> wagons = new ArrayList<>();

    public LocomotiveEntity() {}

    public LocomotiveEntity(String locomotiveCode, String modelPower, String operatorAxis) {
        this.locomotiveCode = locomotiveCode;
        this.modelPower = modelPower;
        this.operatorAxis = operatorAxis;
    }

    public void addWagon(WagonEntity wagon) {
        wagon.setLocomotive(this);
        this.wagons.add(wagon);
    }

    public String getLocomotiveCode() { return locomotiveCode; }
    public void setLocomotiveCode(String locomotiveCode) { this.locomotiveCode = locomotiveCode; }
    public String getModelPower() { return modelPower; }
    public void setModelPower(String modelPower) { this.modelPower = modelPower; }
    public String getOperatorAxis() { return operatorAxis; }
    public void setOperatorAxis(String operatorAxis) { this.operatorAxis = operatorAxis; }
    public List<WagonEntity> getWagons() { return wagons; }
}

