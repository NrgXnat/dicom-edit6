/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.UppercaseFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.dicomedit.*;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.DicomObjectVisitor;
import org.nrg.dicom.mizer.tags.Tag;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.tags.TagPrivate;
import org.nrg.dicom.mizer.tags.TagPrivateCreator;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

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
    public Value apply(final List<Value> values, final DicomObjectI dicomObject) throws ScriptEvaluationException {

        DicomObjectVisitor visitor = new RetainPrivateTagsDicomObjectVisitor( values);
        visitor.visit( dicomObject);
        dicomObject.deleteEmptyPrivateBlocks();

        return AbstractMizerValue.VOID;
    }

    protected class RetainPrivateTagsDicomObjectVisitor extends DicomObjectVisitor {
        private List<TagPath> tagPathsToRetain = null;
        public  RetainPrivateTagsDicomObjectVisitor( List<Value> values) {

            this.tagPathsToRetain = values.stream().map(v -> {
                try {
                    return TagPathFactory.createDE6Instance( v.asString());
                } catch (MizerException e) {
                    throw new IllegalArgumentException(String.format("Argument %s is not a valid tagPath.", v.asString()));
                }
            }).collect(Collectors.toList());
        }
        @Override
        public void visitTag( TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
            logger.trace( "VisitTag tagPath {}", tagPath);
            logger.trace( "VisitTag tag {}", dicomElement.tagString());
            logger.trace( "VisitTag dobj \n{}", dicomObject.toCompleteString());
            Tag lastTag = tagPath.getLastTag();
            if( lastTag instanceof TagPrivate && ! (lastTag instanceof TagPrivateCreator)) {
                if( tagPathsToRetain.stream().noneMatch( isAncestor( tagPath).or( isChild( tagPath)))) {
                    logger.trace( "VisitTag Delete tag {}", dicomElement.tagString());
                    dicomObject.delete( dicomElement.tag());
                }
            }
        }

        @Override
        public void visitSequenceTag(Tag tag, TagPath tpContext, DicomElementI dicomElement, DicomObjectI dicomObject) {
            logger.trace( "VisitSequenceTag tag {}", tag);
            logger.trace( "VisitSequenceTag tpContext {}", tpContext);
            logger.trace( "VisitSequenceTag tag {}", dicomElement.tagString());
            logger.trace( "VisitSequenceTag dobj \n{}", dicomObject.toCompleteString());
            if( tag.isPrivate()) {
                TagPath thisTagPath = new TagPath( tpContext).addTag( tag);
                if( tagPathsToRetain.stream().noneMatch( isAncestor( thisTagPath).or( isChild( thisTagPath)))) {
                    logger.trace( "VisitTag Delete tag {} in context '{}'", dicomElement.tagString(), tpContext);
                    dicomObject.delete( dicomElement.tag());
                    return;
                }
            }
            super.visitSequenceTag(tag, tpContext, dicomElement, dicomObject);
        }
    }

    public Predicate<TagPath> isMatch( TagPath tagPath) {
        return tp -> tp.isMatch(tagPath);
    }

    public Predicate<TagPath> isAncestor ( TagPath tpTest) {
        return tagPathToRetain -> {
            boolean match;
            TagPath tp = new TagPath();
            for (Tag t : tagPathToRetain.getTags()) {
                tp.addTag(t);
                match = tp.isMatch( tpTest);
                if( match) { return true;}
            }
            return false;
        };
    }

    public Predicate<TagPath> isChild ( TagPath tpTest) {
        return tagPathToRetain -> {
            if( tpTest.size() > tagPathToRetain.size()) {
                List<Tag> parentTagList = tpTest.getTags().stream().limit( tagPathToRetain.size()).collect(Collectors.toList());
                TagPath parentTagPath = new TagPath( parentTagList);
                return tagPathToRetain.isMatch( parentTagPath);
            }
            return false;
        };
    }

}
