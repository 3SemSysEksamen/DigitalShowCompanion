package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.address.Country;
import org.example.backend.model.enums.AppUserRole;
import org.example.backend.model.show.Ring;
import java.util.HashSet;
import java.util.Set;

@Entity
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "app_user_id")
    private int id;
    @Column(name = "e_mail", unique = true)
    private String email;
    private String passwordHash;
    @Column(name = "app_user_name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "nationality_country_code")
    private Country nationality;

    @Enumerated(EnumType.STRING)
    @Column(name = "app_user_role")
    private AppUserRole role;

    @ManyToMany
    @JoinTable(name = "dog_owner",
    joinColumns = @JoinColumn(name = "app_user_id"),
    inverseJoinColumns = @JoinColumn(name = "dog_id"))
    private Set<Dog> dogsIOwn;

    @ManyToMany
    @JoinTable(name = "dog_follow",
    joinColumns = @JoinColumn(name = "app_user_id"),
    inverseJoinColumns = @JoinColumn(name = "dog_id"))
    private Set<Dog> dogsIFollow = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "ring_follow",
            joinColumns = @JoinColumn(name = "app_user_id"),
            inverseJoinColumns = @JoinColumn(name = "ring_id")
    )
    private Set<Ring> ringsIFollow = new HashSet<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Country getNationality() {
        return nationality;
    }

    public void setNationality(Country nationality) {
        this.nationality = nationality;
    }

    public AppUserRole getRole() {
        return role;
    }

    public void setRole(AppUserRole role) {
        this.role = role;
    }

    public Set<Dog> getDogsIOwn() {
        return dogsIOwn;
    }

    public void setDogsIOwn(Set<Dog> dogsIOwn) {
        this.dogsIOwn = dogsIOwn;
    }

    public Set<Dog> getDogsIFollow() {
        return dogsIFollow;
    }

    public void setDogsIFollow(Set<Dog> dogsIFollow) {
        this.dogsIFollow = dogsIFollow;
    }

    public Set<Ring> getRingsIFollow() {
        return ringsIFollow;
    }

    public void setRingsIFollow(Set<Ring> ringsIFollow) {
        this.ringsIFollow = ringsIFollow;
    }
}
