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
import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.DicomObjectVisitor;
import org.nrg.dicom.mizer.tags.Tag;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.tags.TagPrivate;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Retain private tags matching the provided white-listed tags, remove all other private tags.
 *
 */
public class RetainPrivateTagsScriptFunction extends AbstractScriptFunction {

    private static final Logger logger = LoggerFactory.getLogger(RetainPrivateTagsScriptFunction.class);

    public RetainPrivateTagsScriptFunction() {
        super("retainPrivateTags", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(final List<Value> values, DicomObjectI dicomObject) throws ScriptEvaluationException {

        DicomObjectVisitor visitor = new DicomObjectVisitor() {
            @Override
            public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
                logger.debug("RetainPrivateTags:" +  tagPath + " : " + dicomElement);
                if( tagPath.getLastTag() instanceof TagPrivate) {
                    if (! isWhiteListed(tagPath, values)) {
                        dicomObject.delete(tagPath);
                    }
                }
            }

            @Override
            public void visitSequenceTag( Tag tag, TagPath tpContext, DicomElementI dicomElement, DicomObjectI parentDicomObject) {
                logger.debug("RetainPrivateTags::visitSequenceTag Tag" +  tag + " TagPath " + tpContext + " DicomElementI " + dicomElement);
                TagPath sequencePath = (new TagPath(tpContext)).addTag(tag);
                if( tag instanceof TagPrivate) {
                    if (isWhiteListed(sequencePath, values)) {
                        super.visitSequenceTag(tag, tpContext, dicomElement, parentDicomObject);
                    } else {
                        parentDicomObject.delete(sequencePath);
                    }
                }
            }

            /*
                Determine if an element is white listed. In this general function, all private
                elements are deleted. An override list allows the user to specify specific
                private elements to be white listed.
                This code was part of the visitTag method, but we needed to add a visitSequenceTag
                method and did not want duplicate code in the two methods.
             */
            private boolean isWhiteListed(TagPath tagPath, final List<Value> whiteListValues) {
                for( Value v: values) {
                    try {
                        TagPath tp = TagPathFactory.createDE6Instance(v.asString());
                        if (tp.isMatch(tagPath)) {
                            return true;
                        }
                    }
                    catch( MizerException e) {
                        String msg = "function arg tagPath: " + v.asString();
                        logger.error( msg);
//                        throw new ScriptEvaluationException( msg, e);
                    }
                }
                return false;
            }
        };
        visitor.visit( dicomObject);

        return AbstractMizerValue.VOID;
    }
}
