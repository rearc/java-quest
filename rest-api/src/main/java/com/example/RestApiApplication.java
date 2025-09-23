package com.example;

import io.dropwizard.core.Application;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.db.DataSourceFactory;
import io.dropwizard.migrations.MigrationsBundle;
import org.jdbi.v3.core.Jdbi;

public class RestApiApplication extends Application<RestApiConfiguration> {
    public static void main(String[] args) throws Exception {
        new RestApiApplication().run(args);
    }

    @Override
    public void initialize(Bootstrap<RestApiConfiguration> bootstrap) {
        bootstrap.addBundle(new MigrationsBundle<RestApiConfiguration>() {
            @Override
            public DataSourceFactory getDataSourceFactory(RestApiConfiguration configuration) {
                return configuration.getDataSourceFactory();
            }
        });
    }

    @Override
    public void run(RestApiConfiguration configuration, Environment environment) {
        Jdbi jdbi = Jdbi.create(
                configuration.getDataSourceFactory().build(environment.metrics(), "database"));

        environment.jersey().register(new ConferenceResource(jdbi));
    }
}