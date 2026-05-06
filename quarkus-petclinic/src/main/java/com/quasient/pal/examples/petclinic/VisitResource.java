package com.quasient.pal.examples.petclinic;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.net.URI;

@Path("/api/owners/{ownerId}/pets/{petId}/visits")
public class VisitResource {

    @GET
    public Response list(@PathParam("ownerId") Long ownerId, @PathParam("petId") Long petId) {
        Pet pet = Pet.findById(petId);
        if (pet == null || pet.owner == null || !pet.owner.id.equals(ownerId)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(pet.visits).build();
    }

    @POST
    @Transactional
    public Response create(@PathParam("ownerId") Long ownerId, @PathParam("petId") Long petId, @Valid Visit visit) {
        Pet pet = Pet.findById(petId);
        if (pet == null || pet.owner == null || !pet.owner.id.equals(ownerId)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        visit.pet = pet;
        pet.visits.add(visit);
        visit.persist();
        return Response.created(URI.create("/api/owners/" + ownerId + "/pets/" + petId + "/visits/" + visit.id))
                .entity(visit)
                .build();
    }
}
