/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.LowercaseFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationRuntimeException;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.util.List;

public class ValueAtFunction extends AbstractScriptFunction {

    public ValueAtFunction() {
        super("valueAt", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) throws ScriptEvaluationException {
        List<TagPath> tagPaths = getTagPaths(values);
        if( tagPaths.size() != 1) {
            throw new ScriptEvaluationRuntimeException("valueAt function requires a single TagPath argument: " + tagPaths);
        }
        TagPath tagPath = tagPaths.get(0);
        if( ! tagPath.isSingular()) {
            throw new ScriptEvaluationRuntimeException("valueAt function requires a singular TagPath argument: " + tagPath);
        }
        return new ConstantValue( dicomObject.getString( tagPath));
    }
}
