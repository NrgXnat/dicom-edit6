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
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.text.MessageFormat;
import java.util.List;

public class LowercaseScriptFunction extends AbstractScriptFunction {

    public LowercaseScriptFunction() {
        super("lowercase", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) throws ScriptEvaluationException {
        if( values.size() == 1 ) {
            final String value = (values.get(0).asObject() instanceof TagPath)? dicomObject.getString((TagPath)values.get(0).asObject()): values.get(0).asString();
            return (value != null)? new ConstantValue(value.toLowerCase()): new ConstantValue(AbstractMizerValue.VOID);
        }
        else {
            throw new ScriptEvaluationException(MessageFormat.format("Illegal number of arguments in script function 'lowwercase'. Expect 1, has {0}", values.size()));
        }
    }
}
