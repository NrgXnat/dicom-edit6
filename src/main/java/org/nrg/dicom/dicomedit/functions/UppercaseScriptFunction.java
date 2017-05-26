/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.UppercaseFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.mizer.variables.Value;

import java.util.List;

/**
 * Created by drm on 4/24/16.
 */
public class UppercaseScriptFunction extends ScriptFunction {

    public UppercaseScriptFunction() {
        super("uppercase", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> values) {

        return new Value( values.get(0).asString().toUpperCase());
    }
}
