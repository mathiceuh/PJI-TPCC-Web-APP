package com.oltpbenchmark.benchmarks.tpcc.config;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.Client;
import com.oltpbenchmark.benchmarks.tpcc.repository.ClientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ClientRepository clientRepository;

    public DataInitializer(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // L'injection automatique a été retirée pour permettre des tests manuels
    }
}
