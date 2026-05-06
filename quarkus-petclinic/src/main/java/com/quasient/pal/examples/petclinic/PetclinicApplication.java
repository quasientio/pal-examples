package com.quasient.pal.examples.petclinic;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

@QuarkusMain
public class PetclinicApplication {

    public static void main(String[] args) {
        Quarkus.run(args);
    }
}
