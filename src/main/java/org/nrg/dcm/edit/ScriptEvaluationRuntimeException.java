/*
 * DicomEdit: org.nrg.dcm.edit.ScriptEvaluationException
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.dcm.edit;

/**
 * @author Kevin A. Archie karchie@npg.wustl.edu
 *
 */
public class ScriptEvaluationRuntimeException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     *
     * @param message
     */
    public ScriptEvaluationRuntimeException(final String message) {
	super(message);
    }

    /**
     * @param cause
     */
    public ScriptEvaluationRuntimeException(final Throwable cause) {
	super(cause);
    }

    /**
     * @param message
     * @param cause
     */
    public ScriptEvaluationRuntimeException(String message, Throwable cause) {
	super(message, cause);
    }
}
