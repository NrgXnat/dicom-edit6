/*
 * DicomEdit: ScriptEvaluationRuntimeException
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

/**
 * A run-time exception indicating an error within a script.
 */
public class ScriptEvaluationRuntimeException extends RuntimeException {
    /**
     * Creates a new exception with the specified message.
     *
     * @param message The detailed exception message.
     */
    public ScriptEvaluationRuntimeException(final String message) {
        super(message);
    }

    /**
     * Creates a new exception with the specified root cause.
     *
     * @param cause The root cause of the exception.
     */
    public ScriptEvaluationRuntimeException(final Throwable cause) {
        super(cause);
    }

    /**
     * Creates a new exception with the specified message and root cause.
     *
     * @param message The detailed exception message.
     * @param cause   The root cause of the exception.
     */
    public ScriptEvaluationRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
