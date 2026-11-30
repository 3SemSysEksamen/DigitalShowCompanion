package model.showing;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Ring {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ring_id")
    private int id;

    @ManyToOne
    @JoinColumn(name = "show_day_id")
    private ShowDay showDay;
    private String ringName;
    private String location;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ShowDay getShowDay() {
        return showDay;
    }

    public void setShowDay(ShowDay showDay) {
        this.showDay = showDay;
    }

    public String getRingName() {
        return ringName;
    }

    public void setRingName(String ringName) {
        this.ringName = ringName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return "Ring{" +
                "id=" + id +
                ", showDay=" + showDay +
                ", ringName='" + ringName + '\'' +
                ", location='" + location + '\'' +
                '}';
    }
}
