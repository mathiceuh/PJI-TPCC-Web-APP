/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableCaching
@EntityScan("com.oltpbenchmark.benchmarks.tpcc.model.entities")
@EnableJpaRepositories
public class App {

  public static void main(String[] args) {
      SpringApplication.run(App.class, args);
  }
}