/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.FormatFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;


import org.nrg.dicom.dicomedit.annotation.DicomEditFunction;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.util.List;
import java.util.Properties;

/**
 * Always false.
 */
@DicomEditFunction(name = "false", namespace = "")
public class FalseFunction extends AbstractScriptFunction {

    public FalseFunction(Properties properties) {
        super(properties);
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) {
        return new ConstantValue(false);
    }
}
