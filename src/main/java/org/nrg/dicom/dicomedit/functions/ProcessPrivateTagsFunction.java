/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.UppercaseFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.nrg.dicom.dicomedit.DupPrivateBlockTerminator;
import org.nrg.dicom.dicomedit.MissingPrivateBlockIDDoctor;
import org.nrg.dicom.dicomedit.MissingPrivateCreatorIDPrognosticator;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictEntry;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictionary;
import org.nrg.dicom.dicomedit.dict.PrivateTagDictionaryFactory;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.DicomObjectVisitor;
import org.nrg.dicom.mizer.tags.Tag;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Process private tags according to the private dictionary, remove all other private tags.
 * Uses DupPrivateBlockTerminator to fix non-conforming DICOM that has private creator ids in the same group.
 * Has a MissingPrivateBlockIDDoctor to fix non-conforming DICOM with missing private creator ids but is not applying
 * it in this implementation.
 *
 */
public class ProcessPrivateTagsFunction extends AbstractScriptFunction {

    private final PrivateTagDictionaryFactory dictionaryFactory;
    private final DupPrivateBlockTerminator terminator;
    private final MissingPrivateBlockIDDoctor doctor;
    private static final Logger logger = LoggerFactory.getLogger(ProcessPrivateTagsFunction.class);

    public ProcessPrivateTagsFunction( PrivateTagDictionaryFactory dictionaryFactory) {
        super("processPrivateTags", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
        this.dictionaryFactory = dictionaryFactory;
        this.terminator = new DupPrivateBlockTerminator();
        this.doctor = new MissingPrivateBlockIDDoctor( new MissingPrivateCreatorIDPrognosticator());
    }

    @Override
    public Value apply(final List<Value> values, final DicomObjectI dicomObject) throws ScriptEvaluationException {
        if( ! values.isEmpty()) {
            String dictionaryLabel = values.get(0).asString();
            PrivateTagDictionary dictionary = dictionaryFactory.getDictionary( dictionaryLabel)
                    .orElseThrow( () -> new ScriptEvaluationException( String.format("Unknown tag dictionary '%s'.", dictionaryLabel))
            );

            DicomObjectVisitor visitor = new ProcessPrivateTagsVisitor( dictionary);
            terminator.visit( dicomObject);
//            doctor.visit( dicomObject);
            visitor.visit( dicomObject);
        }
        return AbstractMizerValue.VOID;
    }

    protected class ProcessPrivateTagsVisitor extends DicomObjectVisitor {
        private final PrivateTagDictionary dictionary;
        public ProcessPrivateTagsVisitor( PrivateTagDictionary dictionary) {
            this.dictionary = dictionary;
        }
        @Override
        public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
            if( tagPath.isPrivate() && ! tagPath.isPrivateCreatorID()) {
                process(tagPath, dicomElement, dicomObject);
            }
        }
        @Override
        public void visitSequenceTag(Tag tag, TagPath tpContext, DicomElementI dicomElement, DicomObjectI dicomObject) {
            TagPath thisTagPath = new TagPath( tpContext).addTag( tag);
            if( thisTagPath.isPrivate() && ! thisTagPath.isPrivateCreatorID()) {
                process(thisTagPath, dicomElement, dicomObject);
            } else {
                super.visitSequenceTag(tag, tpContext, dicomElement, dicomObject);
            }
        }

        private void process( TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject ) {
            logger.trace( String.format("visitTag tagPath %s tag 0x%08X", tagPath, dicomElement.tag()));
            Optional<PrivateTagDictEntry> o_entry = dictionary.getEntry( tagPath);
            if( o_entry.isPresent() ) {
                PrivateTagDictEntry dictEntry = o_entry.get();
                switch (dictEntry.getAction()) {
                    case KEEP:
                        logger.debug("Keep " + tagPath);
                        break;
                    case HASH:
                    case SHIFT:
                    case DELETE:
                    case REVIEW:
                        dicomObject.delete( dicomElement.tag());
                        logger.trace("Action: " + dictEntry.getAction() + ": Delete " + tagPath);
                        break;
                    default:
                        dicomObject.delete( dicomElement.tag());
                        logger.trace("Unknown Action: " + dictEntry.getAction() + ": Delete " + tagPath);
                        break;
                }
            }
            else {
                dicomObject.delete( dicomElement.tag());
                logger.trace("Tag not in dictionary: delete " + tagPath);
            }
        }
    }
}
