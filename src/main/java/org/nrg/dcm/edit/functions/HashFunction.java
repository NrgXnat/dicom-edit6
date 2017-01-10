/*
 * DicomEdit: org.nrg.dcm.edit.functions.HashFunction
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
public class HashFunction implements Function {

    @Override
    public String getName() {
        return "hash";
    }

    @Override
    public String getUsage() {
        return "Usage";
    }

    @Override
    public Value execute(List<Value> args) {
        return null;
    }
}
