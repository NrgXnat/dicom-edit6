/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.UppercaseFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.util.List;

public class EqualsFunction extends AbstractScriptFunction {

    public EqualsFunction() {
        super("equals", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) {
        List<Value> flatValueList = flattenValueList(values);
        if( flatValueList.size() < 2) { return new ConstantValue(false); }
        Value testValue = flatValueList.get(0);
        for( Value v: flatValueList) {
            if( ! testValue.equals(v)) {
                return new ConstantValue(false);
            }
        }
        return new ConstantValue(true);
    }
}
