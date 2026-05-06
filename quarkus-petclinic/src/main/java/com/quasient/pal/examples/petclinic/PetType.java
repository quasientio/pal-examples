package com.quasient.pal.examples.petclinic;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "pet_types")
public class PetType extends PanacheEntity {

    @NotBlank
    @Column(name = "name")
    public String name;
}
