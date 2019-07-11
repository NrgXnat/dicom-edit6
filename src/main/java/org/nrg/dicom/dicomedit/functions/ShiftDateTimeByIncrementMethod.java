/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.UppercaseFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.dicomedit.TagPathFactory;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationRuntimeException;
import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.DicomObjectVisitor;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Hash the referenced uids and prepend the prefix.
 *
 */
public class ShiftDateTimeByIncrementMethod extends AbstractScriptFunction {

    private static final Logger logger = LoggerFactory.getLogger(ShiftDateTimeByIncrementMethod.class);
    private SimpleDateFormat dateFormat;

    public ShiftDateTimeByIncrementMethod() {
        super("shiftDateTimeSequenceByIncrement", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
        this.dateFormat = new SimpleDateFormat("yyyyMMddHHmmss.S");
    }

    @Override
    public Value apply(final List<Value> values, DicomObjectI dicomObject) throws ScriptEvaluationException {

        if (values.size() > 1) {

            final int increment = values.get(0).asInteger();
            final List<Value> tagPathValues = values.subList(1, values.size());

            DicomObjectVisitor visitor = new DicomObjectVisitor() {
                @Override
                public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
                    logger.debug(tagPath + " : " + dicomElement);
                    for (Value v : tagPathValues) {
                        try {
                            TagPath tp = TagPathFactory.createDE6Instance(v.asString());
                            if (tp.isMatch(tagPath)) {
                                String dateTimeString = dicomObject.getString( dicomElement.tag());
                                String shiftedDateTimeString = shiftDateTime( increment, dateTimeString);
                                dicomObject.putString( dicomElement.tag(), shiftedDateTimeString);
                                return;
                            }
                        } catch (MizerException e) {
                            String msg = "function arg tagPath: " + v.asString();
                            logger.error(msg);
//                            throw new ScriptEvaluationException( msg, e);
                        }
                    }
                }

                @Override
                public void visitSequenceTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) { /* ignore */ }
            };

            visitor.visit(dicomObject);

        } else {
            tooFewArguments( values);
        }

        return AbstractMizerValue.VOID;
    }

    /**
     * Generate a new UID by appending the hash of the provided value to the prefix.
     *
     * @param increment The increment in seconds.
     * @param dateTimeString The value to be shifted.
     * @return the shifted DateTime as String.
     * @throws ScriptEvaluationException
     */
    protected String shiftDateTime( int increment, String dateTimeString) throws ScriptEvaluationException {
        try {
            final Date date = dateFormat.parse(dateTimeString);
            Calendar c = Calendar.getInstance();
            c.setTime(date);
            c.add(Calendar.SECOND, increment);

            return dateFormat.format(c.getTime());

        } catch (ParseException e) {
            throw new ScriptEvaluationException(MessageFormat.format("Failed to parse datetime '{0}'. Expected yyyyMMddHHmmss.S", dateTimeString), e);
        }
    }

    protected void tooFewArguments(List<Value> values) {

        String arguments;
        switch (values.size()) {
            case 0:
                arguments = "null";
                break;
            case 1:
                arguments = values.get(0).asString();
                break;
            default:
                arguments = null;
        }

        MessageFormat message = new MessageFormat("shiftDateTimeByIncrement illegal arguments: '{0}'. Expect increment-in-seconds, tagpath-string");
        throw new ScriptEvaluationRuntimeException(message.format(arguments));
    }

}
