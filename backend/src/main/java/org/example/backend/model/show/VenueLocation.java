package org.example.backend.model.show;

import jakarta.persistence.*;

@Entity
public class VenueLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "venue_location_id")
    private int id;

    @Column(name = "venue_location_name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "venue_id")
    private Venue venue;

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
}
