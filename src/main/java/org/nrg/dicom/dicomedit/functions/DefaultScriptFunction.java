/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.DefaultFunction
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
public class DefaultScriptFunction extends ScriptFunction {

    static String FUNCTION_NAME = "default";

    public DefaultScriptFunction() {
        super(FUNCTION_NAME, ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    public Value execute(List<Value> args) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        sb.append( FUNCTION_NAME);
        for (Value arg : args) {
            sb.append(",");
            sb.append(arg.asString());
        }
        sb.append("]");

        return new Value( sb.toString());
    }

    @Override
    public String getUsage() {
        return "Usage: default function just echos arguments.";
    }
}
