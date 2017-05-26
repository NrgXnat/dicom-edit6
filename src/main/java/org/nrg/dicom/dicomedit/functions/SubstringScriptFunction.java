/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.SubstringFunction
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
public class SubstringScriptFunction extends ScriptFunction {

    public SubstringScriptFunction() {
        super("substring", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> values) {
        String s = values.get(0).asString();
        int beginIndex = values.get(1).asInteger();
        int endIndex = values.get(2).asInteger();

        return new Value( s.substring(beginIndex, endIndex));
    }
}
