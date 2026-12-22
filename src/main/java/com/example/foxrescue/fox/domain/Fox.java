package com.example.foxrescue.fox.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rescued_foxes")
public class Fox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FoxSpecies species;

    @Column(name = "age_months", nullable = false)
    private Integer ageMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RescueStatus status;

    protected Fox() {
        // JPA precisa de um construtor sem argumentos para reconstruir a entidade.
    }

    public Fox(String name, FoxSpecies species, Integer ageMonths) {
        this.name = name;
        this.species = species;
        this.ageMonths = ageMonths;
        this.status = RescueStatus.IN_CARE;
    }

    public void updateDetails(String name, FoxSpecies species, Integer ageMonths) {
        this.name = name;
        this.species = species;
        this.ageMonths = ageMonths;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public FoxSpecies getSpecies() {
        return species;
    }

    public Integer getAgeMonths() {
        return ageMonths;
    }

    public RescueStatus getStatus() {
        return status;
    }
}
