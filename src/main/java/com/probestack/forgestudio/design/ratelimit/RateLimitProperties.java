package com.probestack.forgestudio.design.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Settings of the rate limit: how many calls one consumer may make in a minute. */
@ConfigurationProperties(prefix = "app.rate-limit")
public class RateLimitProperties {

    private boolean enabled = true;
    private int requestsPerMinute = 120;

    /**
     * Tells whether the limit is applied.
     *
     * @return true when it is
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Switches the limit on or off.
     *
     * @param enabled true to apply the limit
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Calls one consumer may make in one minute; the one after that is answered with 429.
     *
     * @return the number of calls
     */
    public int getRequestsPerMinute() {
        return requestsPerMinute;
    }

    /**
     * Sets how many calls one consumer may make in one minute.
     *
     * @param requestsPerMinute the number of calls
     */
    public void setRequestsPerMinute(int requestsPerMinute) {
        this.requestsPerMinute = requestsPerMinute;
    }
}
