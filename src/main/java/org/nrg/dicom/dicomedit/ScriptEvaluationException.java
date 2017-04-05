/*
 * DicomEdit: ScriptEvaluationException
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

/**
 * An exception indicating an error within a script.
 */
public class ScriptEvaluationException extends Exception {
    /**
     * Creates a new exception with the specified message.
     *
     * @param message The detailed exception message.
     */
    public ScriptEvaluationException(final String message) {
        super(message);
    }

    /**
     * Creates a new exception with the specified root cause.
     *
     * @param cause The root cause of the exception.
     */
    public ScriptEvaluationException(final Throwable cause) {
        super(cause);
    }

    /**
     * Creates a new exception with the specified message and root cause.
     *
     * @param message The detailed exception message.
     * @param cause   The root cause of the exception.
     */
    public ScriptEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}
