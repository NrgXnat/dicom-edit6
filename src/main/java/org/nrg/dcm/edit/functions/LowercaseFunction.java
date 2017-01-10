/*
 * DicomEdit: org.nrg.dcm.edit.functions.LowercaseFunction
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
 * Created by drm on 4/24/16.
 */
public class LowercaseFunction implements Function {

    @Override
    public String getName() {
        return "lowercase";
    }

    @Override
    public String getUsage() { return "Usage";}

    @Override
    public Value execute(List<Value> values) {

        return new Value( values.get(0).asString().toLowerCase());
    }
}
