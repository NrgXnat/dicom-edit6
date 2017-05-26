/*
 * DicomEdit: ScriptReferencedVariable
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.nrg.dicom.mizer.exceptions.MultipleInitializationException;
import org.nrg.dicom.mizer.variables.Value;
import org.nrg.dicom.mizer.variables.Variable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Kevin A. Archie &lt;karchie@wustl.edu&gt;
 *
 */
public final class ScriptReferencedVariable implements Variable {
    private static final Logger logger = LoggerFactory.getLogger(ScriptReferencedVariable.class);
    private final String name;
    private Value   value       = null;
    private Value   initValue   = null;
    private boolean isHidden    = false;
    private String  description = null;
    private String  exportField = null;

    public ScriptReferencedVariable(final String name) {
        this.name = name;
    }

    public ScriptReferencedVariable(final String name, Value value) {
        this.name = name;
        this.value = value;
        this.initValue = value;
    }

    /*
     * (non-Javadoc)
     * @see Variable#getDescription()
     */
    public String getDescription() { return description; }

    /*
     * (non-Javadoc)
     * @see Variable#getExportField()
     */
    public String getExportField() { return exportField; }

    /* (non-Javadoc)
     * @see Variable#getInitialValue()
     */
    public Value getInitialValue() { return initValue; }

    /* (non-Javadoc)
     * @see Variable#getName()
     */
    public String getName() { return name; }

    /* (non-Javadoc)
     * @see Variable#getValue()
     */
    public Value getValue() { return value; }

    /*
     * (non-Javadoc)
     * @see Variable#isHidden()
     */
    public boolean isHidden() { return isHidden; }

    /*
     * (non-Javadoc)
     * @see Variable#setDescription(java.lang.String)
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /*
     * (non-Javadoc)
     * @see Variable#setExportField(java.lang.String)
     */
    public void setExportField(final String exportField) {
        this.exportField = exportField;
    }

    /* (non-Javadoc)
     * @see Variable#setInitialValue(Value)
     */
    public void setInitialValue(final Value value)
            throws MultipleInitializationException {
        if (null == initValue) {
            initValue = value;
        } else {
            throw new MultipleInitializationException(this, value);
        }
    }

    /*
     * (non-Javadoc)
     * @see Variable#setIsHidden(boolean)
     */
    public void setIsHidden(final boolean isHidden) {
        this.isHidden = isHidden;
    }

    /* (non-Javadoc)
     * @see Variable#setValue(java.lang.String)
     */
    public void setValue(final Value value) {
        logger.trace("set {} to {}", this, value);
        this.value = value;
    }


    /*
     * (non-Javadoc)
     * @see java.lang.Object#equals(java.lang.Object)
     */
    public boolean equals(final Object o) {
        return o instanceof Variable && name.equals(((Variable)o).getName());
    }

    /*
     * (non-Javadoc)
     * @see java.lang.Object#hashCode()
     */
    public int hashCode() { return name.hashCode(); }

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    public String toString() {
        return super.toString() + " (" + name + ")";
    }
}
