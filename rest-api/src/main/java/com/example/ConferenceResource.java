package com.example;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Path("/api/conferences")
@Produces(MediaType.APPLICATION_JSON)
public class ConferenceResource {
    private final Jdbi jdbi;

    public ConferenceResource(Jdbi jdbi) {
        this.jdbi = jdbi;
        // Register the Conference mapper
        this.jdbi.registerRowMapper(new ConferenceMapper());
    }

    // Add the mapper class as an inner class
    private static class ConferenceMapper implements RowMapper<Conference> {
        @Override
        public Conference map(ResultSet rs, StatementContext ctx) throws SQLException {
            return new Conference(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("short_name"),
                    rs.getString("abbreviation"),
                    rs.getString("classification"));
        }
    }

    @GET
    public Response getAllConferences() {
        List<Conference> conferences = jdbi.withHandle(handle -> handle
                .createQuery("SELECT id, name, short_name, abbreviation, classification " + "FROM conferences")
                .mapTo(Conference.class).list());
        return Response.ok(conferences).build();
    }

    @GET
    @Path("/{id}")
    public Response getConference(@PathParam("id") int id) {
        return jdbi.withHandle(handle -> handle.createQuery(
                "SELECT id, name, short_name, abbreviation, classification " +
                        "FROM conferences WHERE id = :id")
                .bind("id", id)
                .mapTo(Conference.class)
                .findFirst()
                .map(conference -> Response.ok(conference).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build()));
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createConference(Conference conference) {
        int id = jdbi.withHandle(handle -> handle.createUpdate(
                "INSERT INTO conferences (name, short_name, abbreviation, classification) " +
                        "VALUES (:name, :shortName, :abbreviation, :classification)")
                .bind("name", conference.name())
                .bind("shortName", conference.shortName())
                .bind("abbreviation", conference.abbreviation())
                .bind("classification", conference.classification())
                .executeAndReturnGeneratedKeys("id")
                .mapTo(Integer.class)
                .one());

        return Response
                .created(UriBuilder.fromPath("/api/conferences/{id}").build(id))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateConference(@PathParam("id") int id, Conference conference) {
        int rowsUpdated = jdbi.withHandle(handle -> handle.createUpdate(
                "UPDATE conferences SET name = :name, short_name = :shortName, " +
                        "abbreviation = :abbreviation, classification = :classification " +
                        "WHERE id = :id")
                .bind("id", id)
                .bind("name", conference.name())
                .bind("shortName", conference.shortName())
                .bind("abbreviation", conference.abbreviation())
                .bind("classification", conference.classification())
                .execute());

        if (rowsUpdated == 0) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok().build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteConference(@PathParam("id") int id) {
        int rowsDeleted = jdbi.withHandle(handle -> handle.createUpdate("DELETE FROM conferences WHERE id = :id")
                .bind("id", id)
                .execute());

        if (rowsDeleted == 0) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}