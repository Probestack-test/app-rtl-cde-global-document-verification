package com.probestack.forgestudio.design;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class OpenApiGeneratorApplicationTests {

    /** The service has no default secret, so a test supplies one that exists only for this run. */
    @DynamicPropertySource
    static void serviceSecret(DynamicPropertyRegistry registry) {
        registry.add("app.security.oauth2.client-secret", () -> UUID.randomUUID().toString());
        registry.add("spring.data.mongodb.uri", () -> "mongodb://localhost:27017/test");
    }

    @Test
    void contextLoads() {
    }

}
