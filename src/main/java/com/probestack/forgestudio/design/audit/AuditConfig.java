package com.probestack.forgestudio.design.audit;

import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.mongo.MongoClientSettingsBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Makes the database fail fast: an audit record must never keep a caller waiting for a database that is away. */
@Configuration
@EnableConfigurationProperties(AuditProperties.class)
public class AuditConfig {

    /**
     * Limits every wait of the Mongo driver (finding a server, connecting, reading) to the configured timeout.
     *
     * @param properties the audit settings
     * @return the customizer applied to the Mongo client settings
     */
    @Bean
    MongoClientSettingsBuilderCustomizer mongoTimeouts(AuditProperties properties) {
        int millis = (int) properties.getDatabaseTimeout().toMillis();
        return builder -> builder
                .applyToClusterSettings(cluster -> cluster.serverSelectionTimeout(millis, TimeUnit.MILLISECONDS))
                .applyToSocketSettings(socket -> socket
                        .connectTimeout(millis, TimeUnit.MILLISECONDS)
                        .readTimeout(millis, TimeUnit.MILLISECONDS));
    }
}
