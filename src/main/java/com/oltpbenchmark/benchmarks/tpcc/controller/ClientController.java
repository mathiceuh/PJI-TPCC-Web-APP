package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.config.InterceptorConfigManager;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.Client;
import com.oltpbenchmark.benchmarks.tpcc.repository.ClientRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientRepository clientRepository;
    private final CacheManager cacheManager;
    private final InterceptorConfigManager configManager;

    public ClientController(ClientRepository clientRepository, CacheManager cacheManager, InterceptorConfigManager configManager) {
        this.clientRepository = clientRepository;
        this.cacheManager = cacheManager;
        this.configManager = configManager;
    }

    @GetMapping
    @SuppressWarnings("unchecked")
    public List<Client> getClients() {
        if (configManager.isCacheEnabled()) {
            Cache cache = cacheManager.getCache("clients");
            if (cache != null && cache.get("all") != null) {
                return cache.get("all", List.class);
            }
            List<Client> clients = clientRepository.findAll();
            if (cache != null) {
                cache.put("all", clients);
            }
            return clients;
        } else {
            Cache cache = cacheManager.getCache("clients");
            if (cache != null) {
                cache.clear();
            }
            return clientRepository.findAll();
        }
    }

    @PostMapping("/inject")
    public List<Client> injectClients() {
        List<Client> clients = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            clients.add(new Client("Client_Injecté_" + Math.random(), "client@" + Math.random() + ".com"));
        }
        clientRepository.saveAll(clients);
        
        Cache cache = cacheManager.getCache("clients");
        if (cache != null) cache.clear();
        
        return clients;
    }

    @DeleteMapping
    public void deleteAllClients() {
        clientRepository.deleteAllInBatch();
        Cache cache = cacheManager.getCache("clients");
        if (cache != null) cache.clear();
    }
}
