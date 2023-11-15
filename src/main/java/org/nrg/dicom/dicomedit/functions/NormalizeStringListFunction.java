/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.ReplaceFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.DicomObjectVisitor;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NormalizeStringListFunction extends AbstractScriptFunction {

    private Logger logger = LoggerFactory.getLogger(NormalizeStringListFunction.class);

    public NormalizeStringListFunction() {
        super("normalizeString", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) throws ScriptEvaluationException {
        if (values.size() != 3) {
            throw new ScriptEvaluationException("usage: shiftDateByIncrement[src-date, increment, incrementUnits ]");
        }

        List<TagPath> specifiedTagPaths = getTagPaths( values.get(0).asValueList());
        final String replacementString = (values.size() == 2)? values.get(1).asString(): null;
        NormalizeStringListFunction.Visitor visitor = new NormalizeStringListFunction.Visitor( specifiedTagPaths, replacementString);

        visitor.visit( dicomObject);

        return new ConstantValue(AbstractMizerValue.VOID);
    }

    private class Visitor extends DicomObjectVisitor {
        private List<TagPath> specifiedTagPaths;
        private String replacementString;
        public Visitor( List<TagPath> specifiedTagPaths, String replacementString) {
            this.specifiedTagPaths = Collections.unmodifiableList(new ArrayList<>(specifiedTagPaths));
            this.replacementString = replacementString;
        }

        public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
            specifiedTagPaths.forEach(stp -> doTagPath(stp, tagPath, dicomElement, dicomObject));
        }

        protected void doTagPath( TagPath specifiedTagPath, TagPath testTagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
            if( specifiedTagPath.isMatch(testTagPath)) {
                String string = dicomObject.getString( dicomElement.tag());
                if (string != null) {
                    String normalizedString;
                    if( replacementString == null) {
                        normalizedString = Normalizer.normalize( string, Normalizer.Form.NFD)
                            .replaceAll( "[^\\p{ASCII}]", replacementString);
                    } else {
                        normalizedString = string.replaceAll("[^\\p{ASCII}]", replacementString);
                    }
                    dicomObject.putString(dicomElement.tag(), normalizedString);
                }
            }
        }
    }

}
