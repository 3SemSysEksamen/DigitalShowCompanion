package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.show.ShowDay;

import java.time.LocalTime;

// Ét punkt i dagens program, fx "09:00 Bedømmelse starter i alle ringe"
@Entity
public class ProgramItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "program_item_id")
    private int id;

    private LocalTime startTime;
    private String title;

    @ManyToOne
    @JoinColumn(name = "show_day_id")
    private ShowDay showDay;

    public int getId() {
        return id;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ShowDay getShowDay() {
        return showDay;
    }

    public void setShowDay(ShowDay showDay) {
        this.showDay = showDay;
    }
}
