/*
 * DicomEdit: org.nrg.dcm.edit.functions.ConcatenateFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit.functions;

import org.nrg.dcm.edit.Value;

import java.util.List;

/**
 * Created by drm on 4/20/16.
 */
public class ConcatenateFunction implements Function {

    static String FUNCTION_NAME = "concatenate";

    public String getName() {
        return FUNCTION_NAME;
    }

    @Override
    public String getUsage() {
        return "Usage";
    }

    public Value execute(List<Value> args) {
        StringBuilder sb = new StringBuilder();
        for (Value arg : args) {
            sb.append(arg.asString());
        }

        return new Value( sb.toString());
    }

}
