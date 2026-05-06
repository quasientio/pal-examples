package com.quasient.pal.examples.petclinic;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/owners/{ownerId}/pets")
public class PetResource {

    @GET
    public Response list(@PathParam("ownerId") Long ownerId) {
        Owner owner = Owner.findById(ownerId);
        if (owner == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(owner.pets).build();
    }

    @GET
    @Path("/{petId}")
    public Response get(@PathParam("ownerId") Long ownerId, @PathParam("petId") Long petId) {
        Pet pet = Pet.findById(petId);
        if (pet == null || pet.owner == null || !pet.owner.id.equals(ownerId)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(pet).build();
    }

    @POST
    @Transactional
    public Response create(@PathParam("ownerId") Long ownerId, @Valid Pet pet) {
        Owner owner = Owner.findById(ownerId);
        if (owner == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (pet.type != null && pet.type.id != null) {
            pet.type = PetType.findById(pet.type.id);
        }
        pet.owner = owner;
        owner.pets.add(pet);
        pet.persist();
        return Response.created(URI.create("/api/owners/" + ownerId + "/pets/" + pet.id)).entity(pet).build();
    }

    @PUT
    @Path("/{petId}")
    @Transactional
    public Response update(@PathParam("ownerId") Long ownerId, @PathParam("petId") Long petId, @Valid Pet updated) {
        Pet pet = Pet.findById(petId);
        if (pet == null || pet.owner == null || !pet.owner.id.equals(ownerId)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        pet.name = updated.name;
        pet.birthDate = updated.birthDate;
        if (updated.type != null && updated.type.id != null) {
            pet.type = PetType.findById(updated.type.id);
        }
        return Response.ok(pet).build();
    }

    @DELETE
    @Path("/{petId}")
    @Transactional
    public Response delete(@PathParam("ownerId") Long ownerId, @PathParam("petId") Long petId) {
        Pet pet = Pet.findById(petId);
        if (pet == null || pet.owner == null || !pet.owner.id.equals(ownerId)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        pet.owner.pets.remove(pet);
        pet.delete();
        return Response.noContent().build();
    }
}
