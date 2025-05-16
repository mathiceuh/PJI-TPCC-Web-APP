/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import jakarta.annotation.Nullable;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Transient;

@MappedSuperclass //Without this annotation, markNotNew#{@PrePersist,@PostLoad} will not work for entity subclasses.
public abstract class AbstractEntity<ID> {

    @Transient
    protected boolean isNewEntity = true;

    public boolean isNew() {
        return this.isNewEntity;
    }

    @PrePersist
    @PostLoad
    void markNotNew() {
        this.isNewEntity = false;
    }

    @Nullable
    public abstract ID getId();

    public abstract void setId(ID id);
}