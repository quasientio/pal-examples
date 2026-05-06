package com.quasient.pal.examples.petclinic;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/owners")
public class OwnerResource {

    @GET
    public List<Owner> list(@QueryParam("lastName") String lastName) {
        if (lastName != null && !lastName.isBlank()) {
            return Owner.findByLastName(lastName);
        }
        return Owner.listAll();
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        Owner owner = Owner.findById(id);
        if (owner == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(owner).build();
    }

    @POST
    @Transactional
    public Response create(@Valid Owner owner) {
        owner.persist();
        return Response.created(URI.create("/api/owners/" + owner.id)).entity(owner).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, @Valid Owner updated) {
        Owner owner = Owner.findById(id);
        if (owner == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        owner.firstName = updated.firstName;
        owner.lastName = updated.lastName;
        owner.address = updated.address;
        owner.city = updated.city;
        owner.telephone = updated.telephone;
        return Response.ok(owner).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        Owner owner = Owner.findById(id);
        if (owner == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        owner.delete();
        return Response.noContent().build();
    }
}
