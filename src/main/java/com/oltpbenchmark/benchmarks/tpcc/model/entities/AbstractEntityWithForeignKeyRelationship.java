/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;

@MappedSuperclass //Without this annotation, onPersistCheckidFieldsValuesMatchForeignKeyValues#{@PrePersist} will not work for entity subclasses.
public abstract class AbstractEntityWithForeignKeyRelationship<ID> extends AbstractEntity<ID> {

    /**
     * As the primary key can be modified directly via the instance returned by AbstractEntity#getId() method,
     * this method checks that the values of the foreign key referenced in the primary key
     * match the values of the related fields in the relationship referenced in the primary key.
     * In particular, to guarantee consistency, this check must be triggered before the object is persisted in the database.
     * Note: For updates, no verification is required,
     * as the persistence provider must ensure that the primary key of a managed entity is not modified.
     */
    @PrePersist
    protected abstract void onPersistCheckIdFieldsValuesMatchForeignKeyFieldsValues() throws IllegalStateException;
}