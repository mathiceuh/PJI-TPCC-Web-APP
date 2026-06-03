package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.config.InterceptorConfigManager;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.Client;
import com.oltpbenchmark.benchmarks.tpcc.repository.ClientRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ClientGraphQLController {

    private final ClientRepository clientRepository;
    private final CacheManager cacheManager;
    private final InterceptorConfigManager configManager;

    public ClientGraphQLController(ClientRepository clientRepository, CacheManager cacheManager, InterceptorConfigManager configManager) {
        this.clientRepository = clientRepository;
        this.cacheManager = cacheManager;
        this.configManager = configManager;
    }

    @QueryMapping
    @SuppressWarnings("unchecked")
    public List<Client> clients() {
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

    @MutationMapping
    public List<Client> insertClients() {
        List<Client> clients = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            clients.add(new Client("Client_GraphQL_" + Math.random(), "graphql@" + Math.random() + ".com"));
        }
        clientRepository.saveAll(clients);
        
        Cache cache = cacheManager.getCache("clients");
        if (cache != null) cache.clear();
        
        return clients;
    }
}
