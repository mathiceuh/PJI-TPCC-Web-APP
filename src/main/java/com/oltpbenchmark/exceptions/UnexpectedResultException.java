package com.oltpbenchmark.exceptions;

import java.io.Serial;

/**
 * Thrown from a Procedure to indicate to the Worker
 * that a query or update returned an unexpected result.
 */
public class UnexpectedResultException extends ProcedureException {
    @Serial
    private static final long serialVersionUID = -1L;

    /**
     * Default Constructor
     *
     * @param msg
     * @param ex
     */
    public UnexpectedResultException(String msg, Throwable ex) {
        super(msg, ex);
    }

    /**
     * Constructs a new UnexpectedResultException
     * with the specified detail message.
     */
    public UnexpectedResultException(String msg) {
        this(msg, null);
    }

}
