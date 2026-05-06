package com.quasient.pal.examples.petclinic;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "owners")
public class Owner extends PanacheEntity {

    @NotBlank
    @Column(name = "first_name")
    public String firstName;

    @NotBlank
    @Column(name = "last_name")
    public String lastName;

    @NotBlank
    @Column(name = "address")
    public String address;

    @NotBlank
    @Column(name = "city")
    public String city;

    @NotBlank
    @Digits(fraction = 0, integer = 10)
    @Column(name = "telephone")
    public String telephone;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference("owner-pet")
    public List<Pet> pets = new ArrayList<>();

    public static List<Owner> findByLastName(String lastName) {
        return list("lastName like ?1", lastName + "%");
    }
}
