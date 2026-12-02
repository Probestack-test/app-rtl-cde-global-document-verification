package com.probestack.forgestudio.design.upstream;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings of the verification provider this service forwards to. Every value can be changed through
 * environment variables (see application.properties), so the same build runs against any environment.
 */
@ConfigurationProperties(prefix = "app.equifax")
public class EquifaxProperties {

    private String baseUrl = "https://api.sandbox.equifax.com/business/global-docs-verification/v1";
    private String tokenUrl = "https://api.sandbox.equifax.com/v2/oauth/token";
    private String clientId;
    private String clientSecret;
    private String scope;
    private Duration connectTimeout = Duration.ofSeconds(5);
    private Duration readTimeout = Duration.ofSeconds(10);
    private Duration tokenRefreshSkew = Duration.ofSeconds(60);

    /**
     * Tells whether everything needed to reach the provider is set.
     *
     * @return true when the credentials and both addresses are present
     */
    public boolean isConfigured() {
        return notBlank(clientId) && notBlank(clientSecret) && notBlank(baseUrl) && notBlank(tokenUrl);
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Address of the provider API, without a trailing slash. The operation path is appended to it.
     *
     * @return the address
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Sets the address of the provider API; a trailing slash is removed.
     *
     * @param baseUrl the address
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl == null ? null : baseUrl.replaceAll("/+$", "");
    }

    /**
     * Address that issues access tokens (client credentials grant).
     *
     * @return the address
     */
    public String getTokenUrl() {
        return tokenUrl;
    }

    /**
     * Sets the address that issues access tokens.
     *
     * @param tokenUrl the address
     */
    public void setTokenUrl(String tokenUrl) {
        this.tokenUrl = tokenUrl;
    }

    /**
     * Client id of the application registered with the provider.
     *
     * @return the client id
     */
    public String getClientId() {
        return clientId;
    }

    /**
     * Sets the client id of the application registered with the provider.
     *
     * @param clientId the client id
     */
    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    /**
     * Credential of the application registered with the provider; it comes from the secret store.
     *
     * @return the credential
     */
    public String getClientSecret() {
        return clientSecret;
    }

    /**
     * Sets the credential of the application registered with the provider.
     *
     * @param clientSecret the credential
     */
    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    /**
     * Scope to ask for. When empty none is requested and the provider grants all scopes of the application.
     *
     * @return the scope, possibly empty
     */
    public String getScope() {
        return scope;
    }

    /**
     * Sets the scope to ask for.
     *
     * @param scope the scope, or empty for none
     */
    public void setScope(String scope) {
        this.scope = scope;
    }

    /**
     * How long connecting to the provider may take.
     *
     * @return the timeout
     */
    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    /**
     * Sets how long connecting to the provider may take.
     *
     * @param connectTimeout the timeout
     */
    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    /**
     * How long the provider may take to answer once connected.
     *
     * @return the timeout
     */
    public Duration getReadTimeout() {
        return readTimeout;
    }

    /**
     * Sets how long the provider may take to answer once connected.
     *
     * @param readTimeout the timeout
     */
    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }

    /**
     * A cached token is replaced this long before it ends, so a call never starts with a token about to expire.
     *
     * @return the margin
     */
    public Duration getTokenRefreshSkew() {
        return tokenRefreshSkew;
    }

    /**
     * Sets how long before its end a cached token is replaced.
     *
     * @param tokenRefreshSkew the margin
     */
    public void setTokenRefreshSkew(Duration tokenRefreshSkew) {
        this.tokenRefreshSkew = tokenRefreshSkew;
    }
}
