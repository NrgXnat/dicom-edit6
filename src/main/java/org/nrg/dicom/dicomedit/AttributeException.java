/*
 * DicomEdit: AttributeException
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

/**
 * @author Kevin A. Archie karchie@wustl.edu
 *
 */
public abstract class AttributeException extends Exception {
    private static final long serialVersionUID = -5568999633339020555L;

    public AttributeException(final String s) { super(s); }
}
