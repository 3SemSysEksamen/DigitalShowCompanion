package org.example.backend.model.show;

import jakarta.persistence.*;
import org.example.backend.model.Facility;
import org.example.backend.model.InfoPost;
import org.example.backend.model.ProgramItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class ShowDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "show_day_id")
    private int id;

    private LocalDate showDate;
    private String description;

    @ManyToOne
    @JoinColumn(name = "dog_show_id")
    private DogShow dogShow;

    @OneToMany(mappedBy = "showDay", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Ring> rings = new HashSet<>();

    @OneToMany(mappedBy = "showDay", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("publishedAt ASC")
    private List<InfoPost> infoPosts = new ArrayList<>();

    @OneToMany(mappedBy = "showDay", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startTime ASC")
    private List<ProgramItem> programItems = new ArrayList<>();

    @OneToMany(mappedBy = "showDay", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Facility> facilities = new ArrayList<>();

    public List<InfoPost> getInfoPosts() {
        return infoPosts;
    }

    public List<ProgramItem> getProgramItems() {
        return programItems;
    }

    public List<Facility> getFacilities() {
        return facilities;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getShowDate() {
        return showDate;
    }

    public void setShowDate(LocalDate showDate) {
        this.showDate = showDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DogShow getDogShow() {
        return dogShow;
    }

    public void setDogShow(DogShow dogShow) {
        this.dogShow = dogShow;
    }

    public Set<Ring> getRings() {
        return rings;
    }

    public void setRings(Set<Ring> rings) {
        this.rings = rings;
    }

    @Override
    public String toString() {
        return "ShowDay{" +
                "id=" + id +
                ", showDate=" + showDate +
                ", description='" + description + '\'' +
                ", dogShow=" + dogShow +
                '}';
    }
}
