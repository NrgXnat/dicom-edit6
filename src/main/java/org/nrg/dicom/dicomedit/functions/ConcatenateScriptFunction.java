/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.ConcatenateFunction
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
 * Created by drm on 4/20/16.
 */
public class ConcatenateScriptFunction extends ScriptFunction {

    public ConcatenateScriptFunction() {
        super("concatenate", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    public Value execute(List<Value> args) {
        StringBuilder sb = new StringBuilder();
        for (Value arg : args) {
            sb.append(arg.asString());
        }

        return new Value( sb.toString());
    }

}
