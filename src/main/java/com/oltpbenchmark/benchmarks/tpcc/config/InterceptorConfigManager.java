package com.oltpbenchmark.benchmarks.tpcc.config;

import org.springframework.stereotype.Component;

@Component
public class InterceptorConfigManager {
    private boolean authEnabled = false;
    private boolean cacheEnabled = false;

    public boolean isAuthEnabled() { return authEnabled; }
    public void setAuthEnabled(boolean authEnabled) { this.authEnabled = authEnabled; }

    public boolean isCacheEnabled() { return cacheEnabled; }
    public void setCacheEnabled(boolean cacheEnabled) { this.cacheEnabled = cacheEnabled; }
}
