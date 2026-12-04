package org.example.backend.model.show;

import jakarta.persistence.*;
import org.example.backend.model.Organisation;
import org.example.backend.model.enums.ShowType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class DogShow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dog_show_id")
    private int id;

    private String name;
    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private ShowType showType;

    @ManyToOne
    @JoinColumn(name = "venue_id")
    private Venue venue;

    @ManyToOne
    @JoinColumn(name = "organisation_id")
    private Organisation organisation;

    @OneToMany(mappedBy = "dogShow", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShowDay> showDay = new ArrayList<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Venue getVenue() {
        return venue;
    }

    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    public Organisation getOrganisation() {
        return organisation;
    }

    public void setOrganisation(Organisation organisation) {
        this.organisation = organisation;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public ShowType getShowType() {
        return showType;
    }

    public void setShowType(ShowType showType) {
        this.showType = showType;
    }

    public List<ShowDay> getShowDay() {
        return showDay;
    }

    public void setShowDay(List<ShowDay> showDay) {
        this.showDay = showDay;
    }

    @Override
    public String toString() {
        return "DogShow{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", venue='" + venue + '\'' +
                ", organisation='" + organisation + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", showType=" + showType +
                '}';
    }
}
