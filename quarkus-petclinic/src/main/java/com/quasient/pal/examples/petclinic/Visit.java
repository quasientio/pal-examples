package com.quasient.pal.examples.petclinic;

import com.fasterxml.jackson.annotation.JsonBackReference;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "visits")
public class Visit extends PanacheEntity {

    @Column(name = "visit_date")
    public LocalDate visitDate;

    @NotBlank
    @Column(name = "description")
    public String description;

    @ManyToOne
    @JoinColumn(name = "pet_id")
    @JsonBackReference("pet-visit")
    public Pet pet;
}
