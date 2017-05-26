/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.ReplaceFunction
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
public class ReplaceScriptFunction extends ScriptFunction {

    public ReplaceScriptFunction() {
        super("replace", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> values) {
        String s = values.get(0).asString();
        String pre = values.get(1).asString();
        String post = values.get(2).asString();

        return new Value( s.replace( pre, post));
    }
}
