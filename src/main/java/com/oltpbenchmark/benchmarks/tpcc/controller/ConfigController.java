package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.config.InterceptorConfigManager;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class ConfigController {

    private final InterceptorConfigManager configManager;

    public ConfigController(InterceptorConfigManager configManager) {
        this.configManager = configManager;
    }

    @GetMapping
    public Map<String, Object> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("authEnabled", configManager.isAuthEnabled());
        config.put("cacheEnabled", configManager.isCacheEnabled());
        return config;
    }

    @PostMapping("/auth")
    public Map<String, Object> toggleAuth(@RequestParam(name = "enabled") boolean enabled) {
        configManager.setAuthEnabled(enabled);
        return getConfig();
    }

    @PostMapping("/cache")
    public Map<String, Object> toggleCache(@RequestParam(name = "enabled") boolean enabled) {
        configManager.setCacheEnabled(enabled);
        return getConfig();
    }
}
