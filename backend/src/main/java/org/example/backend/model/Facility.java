package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.Type;
import org.example.backend.model.show.ShowDay;

@Entity
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "facility_id")
    private int facilityId;
    @Enumerated(EnumType.STRING)
    private Type type;
    @Column(name = "facility_name")
    private String name;
    private String location;

    @ManyToOne
    @JoinColumn(referencedColumnName = "show_day_id")
    private ShowDay showDay;

    public int getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(int facilityId) {
        this.facilityId = facilityId;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public ShowDay getShowDay() {
        return showDay;
    }

    public void setShowDay(ShowDay showDayId) {
        this.showDay = showDayId;
    }
}