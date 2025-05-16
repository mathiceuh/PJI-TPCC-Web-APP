/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

@MappedSuperclass //Without this annotation, markNotNew#{@PrePersist,@PostLoad} will not work for entity subclasses.
public abstract class AbstractEntity<ID> implements Persistable<ID> {

    /**
     * /!\ @org.springframework.data.annotation.Transient does not work with JPA entities. /!\
     * We must use @jakarta.persistence.Transient.
     * Note: Transient annotation from the Spring framework could work with other Spring Data modules.
     * @see <a href="https://spring.io/projects/spring-data">Spring Data</a>
     */

    @Transient
    protected boolean isNewEntity = true;

    @Override
    public boolean isNew() {
        return this.isNewEntity;
    }

    @PrePersist
    @PostLoad
    void markNotNew() {
        this.isNewEntity = false;
    }

    public abstract void setId(ID id);
}