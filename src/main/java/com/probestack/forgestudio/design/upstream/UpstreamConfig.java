package com.probestack.forgestudio.design.upstream;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** Wires the HTTP client used to reach the verification provider. */
@Configuration
@EnableConfigurationProperties(EquifaxProperties.class)
public class UpstreamConfig {

    /**
     * A client of its own, apart from the generic downstream one: image verification can take far longer than
     * the generic 5 second response timeout allows.
     */
    @Bean
    RestClient equifaxRestClient(RestClient.Builder builder, EquifaxProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout((int) properties.getConnectTimeout().toMillis());
        requestFactory.setReadTimeout((int) properties.getReadTimeout().toMillis());
        return builder.requestFactory(requestFactory).build();
    }
}
