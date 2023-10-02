/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.ReplaceFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.apache.commons.lang3.StringUtils;
import org.nrg.dicom.dicomedit.ReplaceKnownValueVisitor;
import org.nrg.dicom.dicomedit.ReplaceRecurringValueVisitor;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BlankKnownPHI extends AbstractScriptFunction {

    public BlankKnownPHI() {
        super("blankKnownPHI", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) {

        Map<TagPath, String> valueMap = new HashMap<>();
        for (Value value : flattenValueList(values)) {
            if (value.asObject() instanceof TagPath) {
                TagPath tp = (TagPath) value.asObject();
                if (tp.isSingular()) {
                    String tagValue = dicomObject.getString(tp.getTagsAsArray());
                    if (StringUtils.isNotEmpty(tagValue)) {
                        valueMap.put(tp, tagValue);
                    }
                } else {
                    throw new IllegalArgumentException("Arguments must be tagpaths mapping to a single tag: " + tp);
                }
            } else {
                throw new IllegalArgumentException("Arguments must be tagpaths mapping to a single tag: " + value.asString());
            }
        }

        // This version does not blank originating tags.
//        ReplaceRecurringValueVisitor visitor = new ReplaceRecurringValueVisitor(valueMap);
        // This version blanks all tags
        ReplaceKnownValueVisitor visitor = new ReplaceKnownValueVisitor(valueMap.values());
        visitor.visit(dicomObject);

        return new ConstantValue(AbstractMizerValue.VOID);
    }
}
