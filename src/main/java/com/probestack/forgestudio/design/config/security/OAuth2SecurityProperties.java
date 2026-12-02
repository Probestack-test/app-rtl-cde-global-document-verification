package com.probestack.forgestudio.design.config.security;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for generated OAuth2 and JWT security.
 */
@Validated
@ConfigurationProperties(prefix = "app.security.oauth2")
public class OAuth2SecurityProperties {

    private Mode mode = Mode.SELF_CONTAINED;
    private String issuerUri = "http://localhost:8080";
    private String audience = "generated-service";
    private String clientId = "generated-service-client";
    private String clientSecret;
    private String defaultScopes = "api.read,api.write";
    private long tokenTtlSeconds = 3600;
    private KeyStrategy keyStrategy = KeyStrategy.GENERATED_ON_STARTUP;
    private final Rsa rsa = new Rsa();

    public enum Mode {
        SELF_CONTAINED,
        ENTERPRISE
    }

    public enum KeyStrategy {
        GENERATED_ON_STARTUP,
        STATIC_CONFIG,
        EXTERNAL
    }

    /** Tells whether self contained mode. */
    public boolean isSelfContainedMode() {
        return mode == Mode.SELF_CONTAINED;
    }

    /** Tells whether enterprise mode. */
    public boolean isEnterpriseMode() {
        return mode == Mode.ENTERPRISE;
    }

    /** Returns the default scope list. */
    public List<String> getDefaultScopeList() {
        return Arrays.stream(defaultScopes.split("[,\\s]+"))
                .map(String::trim)
                .filter(scope -> !scope.isEmpty())
                .toList();
    }

    /** Returns the mode. */
    public Mode getMode() {
        return mode;
    }

    /** Sets the mode. */
    public void setMode(Mode mode) {
        this.mode = mode;
    }

    /** Returns the issuer uri. */
    public String getIssuerUri() {
        return issuerUri;
    }

    /** Sets the issuer uri. */
    public void setIssuerUri(String issuerUri) {
        this.issuerUri = issuerUri;
    }

    /** Returns the audience. */
    public String getAudience() {
        return audience;
    }

    /** Sets the audience. */
    public void setAudience(String audience) {
        this.audience = audience;
    }

    /** Returns the client id. */
    public String getClientId() {
        return clientId;
    }

    /** Sets the client id. */
    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    /** Returns the client secret. */
    public String getClientSecret() {
        return clientSecret;
    }

    /** Sets the client secret. */
    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    /** Returns the default scopes. */
    public String getDefaultScopes() {
        return defaultScopes;
    }

    /** Sets the default scopes. */
    public void setDefaultScopes(String defaultScopes) {
        this.defaultScopes = defaultScopes;
    }

    /** Returns the token ttl seconds. */
    public long getTokenTtlSeconds() {
        return tokenTtlSeconds;
    }

    /** Sets the token ttl seconds. */
    public void setTokenTtlSeconds(long tokenTtlSeconds) {
        this.tokenTtlSeconds = tokenTtlSeconds;
    }

    /** Returns the key strategy. */
    public KeyStrategy getKeyStrategy() {
        return keyStrategy;
    }

    /** Sets the key strategy. */
    public void setKeyStrategy(KeyStrategy keyStrategy) {
        this.keyStrategy = keyStrategy;
    }

    /** Returns the rsa. */
    public Rsa getRsa() {
        return rsa;
    }

    public static class Rsa {
        private String privateKeyPem;
        private String publicKeyPem;
        private String keyId = "generated-dev-key";

        public String getPrivateKeyPem() {
            return privateKeyPem;
        }

        public void setPrivateKeyPem(String privateKeyPem) {
            this.privateKeyPem = privateKeyPem;
        }

        public String getPublicKeyPem() {
            return publicKeyPem;
        }

        public void setPublicKeyPem(String publicKeyPem) {
            this.publicKeyPem = publicKeyPem;
        }

        public String getKeyId() {
            return keyId;
        }

        public void setKeyId(String keyId) {
            this.keyId = keyId;
        }
    }
}
