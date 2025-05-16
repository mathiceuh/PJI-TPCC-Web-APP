package com.oltpbenchmark.exceptions;

import java.io.Serial;

/**
 * Thrown from a Procedure to indicate to the Worker
 * that the procedure should be aborted and rolled back.
 */
public class UnprocessableNewOrderException extends ProcedureException {
    @Serial
    private static final long serialVersionUID = -1L;

    /**
     * Default Constructor
     *
     * @param msg
     * @param ex
     */
    public UnprocessableNewOrderException(String msg, Throwable ex) {
        super(msg, ex);
    }

    /**
     * Constructs a new UnprocessableNewOrderException
     * with the specified detail message.
     */
    public UnprocessableNewOrderException(String msg) {
        this(msg, null);
    }

}
