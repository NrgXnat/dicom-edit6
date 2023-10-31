/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.LowercaseFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.nrg.dicom.dicomedit.DateTimeShifter;
import org.nrg.dicom.dicomedit.defaultDateTimeShifter.DateTimeString;
import org.nrg.dicom.dicomedit.defaultDateTimeShifter.DateTimeStringFactory;
import org.nrg.dicom.dicomedit.defaultDateTimeShifter.DefaultDateTimeShifter;
import org.nrg.dicom.dicomedit.defaultDateTimeShifter.MidPointDateTimeFactory;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.DicomObjectVisitor;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.Period;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class AnonymizeAgeFunction extends AbstractScriptFunction {
    private final MidPointDateTimeFactory midPointDateTimeFactory;

    private static final int PATIENT_AGE = 0x00101010;
    private static final int PATIENT_DOB = 0x00100030;
    private static final long APPROX_DAYS_IN_89_YEARS = Math.round( 365.24 * 89);

    public AnonymizeAgeFunction() {
        super("anonymizePatientAge", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
        this.midPointDateTimeFactory = new MidPointDateTimeFactory();
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) throws ScriptEvaluationException {
        OffsetDateTime dob = getDOB( dicomObject);
        if(dob != null) {
            DOBVisitor dobVisitor = new DOBVisitor(dob);
            dobVisitor.visit(dicomObject);
            // maxDuration is the largest interval between DOB and any Date or DateTime, or 0 if DOB is not present.
            Duration maxDuration = dobVisitor.getMaxDuration();
            long days = maxDuration.toDays();
            long dobShift = days - APPROX_DAYS_IN_89_YEARS;
            if( dobShift > 0) {
                DicomObjectVisitor dobShiftVisitor = new DOBShiftVisitor(dobShift);
                dobShiftVisitor.visit(dicomObject);
            }
        }

        Period age = dicomObject.getAge(PATIENT_AGE).orElse(Period.ZERO);
        if( age.getYears() > 89) {
            DicomObjectVisitor patientAgeVisitor = new PatientAgeVisitor();
            patientAgeVisitor.visit(dicomObject);
        }
        return new ConstantValue(AbstractMizerValue.VOID);
    }

    /**
     * Find the Patient's DOB as OffsetDateTime
     *
     * @param dobj The DICOM under scrutiny
     * @return patient's DOB as OffsetDateTime, null if not present.
     */
    private OffsetDateTime getDOB(DicomObjectI dobj) {
        String dobString = dobj.getString(PATIENT_DOB);
        if (!StringUtils.isEmpty( dobString)) {
            DateTimeString dts = DateTimeStringFactory.fromString( dobString).orElse(null);
            if( dts != null) {
                return midPointDateTimeFactory.dateTime(dts);
            }
        }
        return null;
    }

    /**
     * Set all PatientAge tags to "089Y"
     */
    private static class PatientAgeVisitor extends DicomObjectVisitor {
        public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
            if( dicomElement.tag() == PATIENT_AGE) {
                dicomObject.putString(PATIENT_AGE, "089Y");
            }
        }
    }

    /**
     * Find the max interval between any DA an DT and the DOB.
     */
    private class DOBVisitor extends DicomObjectVisitor {
        private final OffsetDateTime dob;
        @Getter
        private Duration maxDuration;

        public DOBVisitor( OffsetDateTime dob) {
            this.dob = dob;
            this.maxDuration = Duration.ZERO;
        }

        private final String[] vrArray = new String[]{"DT", "DA"};
        public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
            if( Arrays.stream(vrArray).anyMatch( vr -> vr.equals(dicomElement.getVRAsString()))) {
                Optional<DateTimeString> dts = DateTimeStringFactory.fromString(dicomObject.getString(dicomElement.tag()));
                if( dts.isPresent()) {
                    final OffsetDateTime dateTime = midPointDateTimeFactory.dateTime((dts.get()));
                    Duration duration = Duration.between( dob, dateTime);
                    if( duration.compareTo(maxDuration) > 0) {
                        maxDuration = duration;
                    }
                }
            }
        }
    }

    /**
     * Shift all occurrences of Patient's Birth Date by specified number of days.
     *
     */
    private static class DOBShiftVisitor extends DicomObjectVisitor {
        private final long shiftInDays;
        public DOBShiftVisitor( long shiftInDays) {
            this.shiftInDays = shiftInDays;
        }
        @Override
        public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
            if( dicomElement.tag() == PATIENT_DOB) {
                DateTimeShifter shifter = new DefaultDateTimeShifter( dicomObject.getString(PATIENT_DOB));
                String shiftedDate = shifter.shift( shiftInDays, "days");
                dicomObject.putString(PATIENT_DOB, shiftedDate);
            }
        }
    }
}
