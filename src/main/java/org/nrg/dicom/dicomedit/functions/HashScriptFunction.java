/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.HashFunction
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
public class HashScriptFunction extends ScriptFunction {

    public HashScriptFunction() {
        super("hash", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> args) {
        return null;
    }
}
