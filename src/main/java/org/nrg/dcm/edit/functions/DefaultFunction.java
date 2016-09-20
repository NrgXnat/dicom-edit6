/*
 * DicomEdit: org.nrg.dcm.edit.functions.DefaultFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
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
public class DefaultFunction implements Function {

    static String FUNCTION_NAME = "default";

    public String getName() {
        return FUNCTION_NAME;
    }

    public Value execute( List<Value> args) {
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
