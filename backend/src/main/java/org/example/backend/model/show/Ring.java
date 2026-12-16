package org.example.backend.model.show;

import jakarta.persistence.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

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

    @ManyToOne
    @JoinColumn(name = "venue_location_id")
    private VenueLocation location;

    @OneToMany(mappedBy = "ring", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JudgingBlock> judgingBlocks = new ArrayList<>();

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

    public VenueLocation getLocation() {
        return location;
    }

    public void setLocation(VenueLocation location) {
        this.location = location;
    }

    public List<JudgingBlock> getJudgingBlocks() {
        return judgingBlocks;
    }

    /**
     * Ringens planlagte start: den tidligste planlagte start blandt dens bedømmelsesblokke.
     * Tidsestimatorens offsets er regnet fra dette tidspunkt, så ring- og raceside
     * skal bruge samme værdi for at vise samme forventede tid. Null hvis ingen blok har en start.
     */
    public LocalTime earliestPlannedStart() {
        return judgingBlocks.stream()
                .map(JudgingBlock::getPlannedStart)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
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
