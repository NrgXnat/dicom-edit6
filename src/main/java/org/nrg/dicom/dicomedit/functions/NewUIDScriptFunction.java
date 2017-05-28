/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.NewUIDFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.dcm4che2.util.UIDUtils;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.UIDValue;
import org.nrg.dicom.mizer.values.Value;

import java.util.List;

/**
 * Created by drm on 4/20/16.
 */
public class NewUIDScriptFunction extends ScriptFunction {

    public NewUIDScriptFunction() {
        super("newUID", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> args) {
        return new UIDValue(UIDUtils.createUID());
    }
}
