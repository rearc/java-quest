package com.example;

import io.dropwizard.db.ManagedDataSource;
import io.dropwizard.testing.ResourceHelpers;
import io.dropwizard.testing.junit5.DropwizardAppExtension;
import io.dropwizard.testing.junit5.DropwizardExtensionsSupport;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.sql.Connection;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@Disabled
@ExtendWith(DropwizardExtensionsSupport.class)
class ConferenceResourceTest {

    private static final DropwizardAppExtension<RestApiConfiguration> APP = new DropwizardAppExtension<>(
            RestApiApplication.class,
            ResourceHelpers.resourceFilePath("test-config.yml"));

    @BeforeAll
    static void setUp() throws Exception {
        ManagedDataSource ds = APP.getConfiguration().getDataSourceFactory().build(
                APP.getEnvironment().metrics(), "migrations-test");

        try (Connection connection = ds.getConnection()) {
            Liquibase migrator = new Liquibase(
                    "migrations-test.xml",
                    new ClassLoaderResourceAccessor(),
                    new JdbcConnection(connection));
            migrator.dropAll();
            migrator.update(""); // Run migrations
        }
    }

    @Test
    void getAllConferences_ShouldReturnConferences() {
        Response response = APP.client()
                .target(String.format("http://localhost:%d/api/conferences", APP.getLocalPort()))
                .request()
                .get();

        assertEquals(200, response.getStatus());
        List<Conference> conferences = response.readEntity(new GenericType<List<Conference>>() {
        });
        assertFalse(conferences.isEmpty());

        Conference conf = conferences.get(0);
        assertNotNull(conf.id());
        assertNotNull(conf.name());
        assertEquals("ACC", conf.shortName());
        assertNotNull(conf.abbreviation());
        assertNotNull(conf.classification());
    }

    @Test
    void getConference_WithValidId_ShouldReturnConference() {
        Response response = APP.client()
                .target(String.format("http://localhost:%d/api/conferences/1", APP.getLocalPort()))
                .request()
                .get();

        assertEquals(200, response.getStatus());
        Conference conf = response.readEntity(Conference.class);
        assertEquals(1, conf.id());
        assertEquals("Atlantic Coast Conference", conf.name());
        assertEquals("ACC", conf.abbreviation());
    }

    @Test
    void getConference_WithInvalidId_ShouldReturn404() {
        Response response = APP.client()
                .target(String.format("http://localhost:%d/api/conferences/999", APP.getLocalPort()))
                .request()
                .get();

        assertEquals(404, response.getStatus());
    }
}