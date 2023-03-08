/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.HashUIDFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.dicomedit.DateTimeShifter;
import org.nrg.dicom.dicomedit.defaultDateTimeShifter.DefaultDateTimeShifter;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.util.List;

public class ShiftDateTimeByIncrementFunction extends AbstractScriptFunction {

    public ShiftDateTimeByIncrementFunction() {
        super("shiftDateTimeByIncrement", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(final List<Value> values, DicomObjectI dicomObject) throws ScriptEvaluationException {
        if (values.size() != 2) {
            throw new ScriptEvaluationException("usage: shiftDateTimeByIncrement[src-date increment-in-seconds ]");
        }

        String dateTimeString = values.get(0).asString();
        final int increment = values.get(1).asInteger();

        try {
            DateTimeShifter shifter = new DefaultDateTimeShifter( dateTimeString);
            String shiftedDate = shifter.shiftBySeconds( increment);
            return new ConstantValue( shiftedDate);
        } catch( Exception e) {
            throw new ScriptEvaluationException(e);
        }
    }

}
