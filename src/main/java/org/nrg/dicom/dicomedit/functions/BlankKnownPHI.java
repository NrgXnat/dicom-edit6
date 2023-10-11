/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.ReplaceFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.dicomedit.FindKnownValueVisitor;
import org.nrg.dicom.dicomedit.ReplaceKnownValueVisitor;
import org.nrg.dicom.dicomedit.ReplaceRecurringValueVisitor;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BlankKnownPHI extends AbstractScriptFunction {

    public BlankKnownPHI() {
        super("blankKnownPHI", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(List<Value> values, DicomObjectI dicomObject) {
        List<TagPath> specifiedTagPaths = flattenValueList(values).stream()
                .filter(value -> value.asObject() instanceof TagPath)
                .map( value -> (TagPath)value.asObject())
                .collect(Collectors.toList());
        FindKnownValueVisitor findKnownValueVisitor = new FindKnownValueVisitor( specifiedTagPaths);
        Map<TagPath, String> valueMap = findKnownValueVisitor.getKnownValues( dicomObject);

        // This version does not blank originating tags.
//        ReplaceRecurringValueVisitor visitor = new ReplaceRecurringValueVisitor(valueMap);
        // This version blanks all tags
        ReplaceKnownValueVisitor visitor = new ReplaceKnownValueVisitor(valueMap.values());
        visitor.visit(dicomObject);

        return new ConstantValue(AbstractMizerValue.VOID);
    }
}
