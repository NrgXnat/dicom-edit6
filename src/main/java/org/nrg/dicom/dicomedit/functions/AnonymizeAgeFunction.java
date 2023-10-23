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
import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.DicomObjectVisitor;
import org.nrg.dicom.mizer.tags.TagPath;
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
        DicomObjectVisitor visitor = new Visitor();
        visitor.visit(dicomObject);
        return new ConstantValue(AbstractMizerValue.VOID);
    }

    protected boolean changeNeeded(DicomObjectI dobj) {
        String patientAgeString = dobj.getString(PATIENT_AGE);
        try {
            int age = Integer.parseInt(patientAgeString.substring(0,3));
            return age > 89;
        } catch (Exception e) {
            throw new ScriptEvaluationRuntimeException("Error parsing patient age: " + patientAgeString);
        }
    }

    private class Visitor extends DicomObjectVisitor {
        public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
            if( dicomElement.tag() == PATIENT_AGE && changeNeeded(dicomObject)) {
                dicomObject.putString(PATIENT_AGE, "089Y");
            }
        }
    }
}
