package model.showing;

import jakarta.persistence.*;

import java.util.Set;

@Entity
public class ShowDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "show_day_id")
    private int id;

    @OneToMany(mappedBy = "show_day", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Ring> rings;




}
