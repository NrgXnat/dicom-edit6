/*
 * DicomEdit: DumpVisitor
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.DicomObjectVisitor;
import org.nrg.dicom.mizer.tags.TagPath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * MissingPrivateBlockIDDoctor visits every tag and finds private creator ids that are missing based
 * on orphan private tags found in the data. It then attempts to guess an appropriate creator-id value. It creates
 * private-creator-id tags for those it can make a guess for. Log a warning for tags that are not resolved.
 *
 * Guessing private-creator-id tag values is delegated to a PrivateCreatorIDTagPrognosticator.
 *
 */
public class MissingPrivateBlockIDDoctor extends DicomObjectVisitor {
    /**
     * Map of integer private-creator-id tags to the values in those tags.
     */
    private Map<TagPath, String> creatorIDMap;
    private final DicomTagPrognosticator prognosticator;
    private final static Logger logger = LoggerFactory.getLogger( MissingPrivateBlockIDDoctor.class);

    public MissingPrivateBlockIDDoctor(DicomTagPrognosticator prognosticator) {
        this.creatorIDMap = new HashMap<>();
        this.prognosticator = prognosticator;
    }

    /**
     * Override this visitor to do the following:
     *
     * 1. visit all tags and identify the private tags.
     * 2. reduce 1 to those missing a private creator id.
     * 3. map 2 to the distinct list of missing creator id tags.
     * 4. reduce 3 to the list of private creator id tags for which there is a guessed value, log the un-guessable.
     * 5. create the tags in 4.
     *
     * @param dicomObject the object under scrutiny.
     */
    @Override
    public void visit( DicomObjectI dicomObject) {
        super.visit(dicomObject);
        List<TagPath> pvtTagsWithMissingIDs = getPvtTagsWithMissingID();
        List<TagPath> missingPvtCreatorIDs = getMissingPvtCreatorIDs( pvtTagsWithMissingIDs);
        processMissingPvtCreatorIDs( missingPvtCreatorIDs, dicomObject);
    }

    /**
     * getPvtTagsWithMissingID
     * Reduce map of all private tags to those missing creator ids.
     *
     * @return
     */
    protected List<TagPath> getPvtTagsWithMissingID() {
        return creatorIDMap.keySet().stream().filter( tp -> creatorIDMap.get(tp) == null).collect(Collectors.toList());
    }

    /**
     * getMissingPvtCreatorIDs
     * Map list of private tagPaths to the list of private-creator-id tags expected by the private tags.
     *
     * @param tagPaths
     * @return
     */
    protected List<TagPath> getMissingPvtCreatorIDs( List<TagPath> tagPaths) {
        return tagPaths.stream()
                .map(TagPath::getExpectedPvtCreatorID)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * processMissingPvtCreatorIDs
     * Divine what the missing private-creator-id value should be and insert it if able, log a warning for tags with unknown values.
     *
     * @param missingCreatorIDs list of creator IDs missing from the DICOM.
     * @param dobj the DICOM object under scrutiny.
     */
    protected void processMissingPvtCreatorIDs( List<TagPath> missingCreatorIDs, DicomObjectI dobj) {
        for( TagPath tp: missingCreatorIDs) {
            Optional<String> o_creatorID = prognosticator.prognosticate( tp, dobj);
            if( o_creatorID.isPresent()) {
                logger.trace( String.format("Add creator-id value %s for %s", o_creatorID.get(), tp));
                dobj.putString( tp.getTagsAsArray(), o_creatorID.get());
            }
            else {
                logger.warn( String.format("Unable to find private-creator-id value for %s", tp));
            }
        }
    }

    /**
     * Visit each tag and add private tags to map of tagPaths to creator IDs.
     *
     * @param tagPath
     * @param dicomElement
     * @param dicomObject
     */
    @Override
    public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
        logger.trace( String.format("Visit tag 0x%08X", dicomElement.tag()));
        if( tagPath.isPrivateCreatorID() ) {
            String pcid = dicomObject.getString( dicomElement.tag());
            creatorIDMap.put( tagPath, pcid);
        }
        else if( tagPath.isPrivate() ) {
            String pcid = dicomObject.getPrivateCreator( tagPath.getLastTag().asInt());
            creatorIDMap.put( tagPath, pcid);
        }
    }

}
