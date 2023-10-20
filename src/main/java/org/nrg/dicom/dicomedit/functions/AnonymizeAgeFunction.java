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
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.util.List;

public class AnonymizeAgeFunction extends AbstractScriptFunction {
    private static int PATIENT_AGE = 0x00101010;
    public AnonymizeAgeFunction() {
        super("anonymizePatientAge", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) throws ScriptEvaluationException {
        if( dicomObject.contains(PATIENT_AGE) && changePatientAge(dicomObject)) {
            dicomObject.putString(PATIENT_AGE, "089Y");
        }
        return new ConstantValue(AbstractMizerValue.VOID);
    }

    protected boolean changePatientAge(DicomObjectI dobj) {
        String patientAgeString = dobj.getString(PATIENT_AGE);
        try {
            int age = Integer.parseInt(patientAgeString.substring(0,3));
            return age > 89;
        } catch (Exception e) {
            throw new ScriptEvaluationRuntimeException("Error parsing patient age: " + patientAgeString);
        }
    }
}
