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
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationRuntimeException;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.tags.*;
import org.nrg.dicom.mizer.values.AbstractMizerValue;
import org.nrg.dicom.mizer.values.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Retain private tags matching the provided white-listed tags, remove all other private tags.
 *
 */
public class RetainPrivateTagsFunction extends AbstractScriptFunction {

    private static final Logger logger = LoggerFactory.getLogger(RetainPrivateTagsFunction.class);

    public RetainPrivateTagsFunction() {
        super("retainPrivateTags", AbstractScriptFunction.DEFAULT_NAMESPACE, "Usage: ", "Description: ");
    }

    @Override
    public Value apply(final List<Value> values, final DicomObjectI dicomObject) throws ScriptEvaluationException {

        try {
            List<TagPath> retainTagPathList = getTagPathsToRetain( values);

            deleteOrphanPvtTags( dicomObject);

            List<TagPath> removeTagPathList = getTagPathsToDelete( retainTagPathList, dicomObject);

            removeTagPathList.forEach(tagPath -> removeTagPath(tagPath, dicomObject));

            new DeleteEmptyPrivateBlocksVisitor().visit(dicomObject);

            new DeleteEmptyPrivateItemsVisitor().visit(dicomObject);

        } catch ( Exception e) {
            throw new ScriptEvaluationException("Error in retainPrivateTags: " + e.getMessage());
        }
        return AbstractMizerValue.VOID;
    }

    /**
     * 1. Filter function arguments for private tagPaths.
     * 2. Add the ancestor paths of each tagPath. This means we explicitly save all parent items.
     * 3. Add the 'match-all'-sequence tag the end of each tag. This enables the tagPath to be treated as a sequence item.
     *    Thus, (2005,{pc id}1010) will be treated as a simple tag or as an alias for (2005,{pc id}1010[%]/* if it happens
     *    to be a sequence item.
     *
     * @param values List of Values from arguments.
     * @return List of private tagPaths.
     * @throws ScriptEvaluationRuntimeException if any argument is not a valid private tagPath.
     */
    private List<TagPath> getTagPathsToRetain(List<Value> values) {
        List<TagPath> tagPathsToRetain = getTagPaths( values);
        Optional<TagPath> tagPathNotPrivate = tagPathsToRetain.stream().filter(tp -> !tp.isPrivate()).findFirst();

        if (tagPathNotPrivate.isPresent()) {
            throw new ScriptEvaluationRuntimeException("TagPath argument in retainPrivateTags is not private: " + tagPathNotPrivate.get());
        }

        List<TagPath> children = tagPathsToRetain.stream()
                .map(this::mapChildren)
                .flatMap(List::stream).collect(Collectors.toList());

        List<TagPath> ancestors = tagPathsToRetain.stream()
                .map(this::mapAncestors)
                .flatMap(List::stream).collect(Collectors.toList());

        tagPathsToRetain.addAll(children);
        tagPathsToRetain.addAll(ancestors);
        return tagPathsToRetain;
    }

    /**
     * Get the list of tagPaths to delete. This list is filtered so that only private tagPaths will be included.
     * Private creator IDs will not be included. Creator IDs need to be addressed separately.
     *
     * @param retainTagPathList the list of tagPaths that are to be retained.
     * @param dicomObject the Dicom object
     * @return the list of tagPaths that should be deleted in the supplied dicom object.
     */
    private List<TagPath> getTagPathsToDelete( List<TagPath> retainTagPathList, DicomObjectI dicomObject) {
        ContainedInListFilter filter = new ContainedInListFilter( retainTagPathList);
        List<TagPath> removeTagPathList = new TagPathCompleteCollector().apply(dicomObject).stream()
                .filter(TagPath::isPrivate)
                .filter(tp->{ return ! tp.isPrivateCreatorID();})
                .filter( filter::notInList)
                .collect(Collectors.toList());

        return removeTagPathList;
    }

    /**
     * Remove the tagPath from the Dicom object.
     *
     * Private TagPaths do not need to be resolved against the Dicom object. TagPaths are created with the block they
     * have in the data. There is no need to look them up by creator ID and that can fail in some data.
     *
     * @param tagPath tagPath to be removed.
     * @param dicomObject remove tagPath from this object.
     */
    private void removeTagPath( TagPath tagPath, DicomObjectI dicomObject) {
        if (dicomObject.contains(tagPath.getTagsAsArray())) {
            dicomObject.delete(tagPath.getTagsAsArray());
        }
        else {
            logger.warn("Can not resolve attribute for deletion: " + tagPath);
        }
    }

    /**
     * Remove orphan private tags.
     *
     * Orphan private tags are private tags in blocks that do not have the required private creator ID tag.
     * These must be removed if we are to have the expected behavior of all private tags being removed if the
     * retain list does not match any tags.
     *
     * @param dicomObject
     */
    private void deleteOrphanPvtTags( DicomObjectI dicomObject) {
        List<TagPath> orphanTagPaths = new TagPathCompleteCollector().apply( dicomObject)
                .stream()
                .filter(TagPath::hasNullPvtCreatorID)
                .collect(Collectors.toList());

        if( logger.isTraceEnabled()) {
            logger.trace("Found {} orphan tagPaths.", orphanTagPaths.size());
            orphanTagPaths.forEach(tp -> logger.trace(tp.toString()));
        }

        new DeleteOrphanPvtTagsVisitor().apply( orphanTagPaths, dicomObject);

        if (logger.isTraceEnabled()) {
            orphanTagPaths = new TagPathCompleteCollector().apply( dicomObject)
                    .stream()
                    .filter(TagPath::hasNullPvtCreatorID)
                    .collect(Collectors.toList());
            logger.trace("Found {} orphan tagPaths.", orphanTagPaths.size());
            orphanTagPaths.forEach(tp -> logger.trace(tp.toString()));
        }
    }

    /**
     * Convert a tagPath into a list of tagPath where the list contains the tagPaths of all attributes leading up to
     * the provided tagPath.
     *
     * For example, (5200,0921)[1]/(2001,{pc}12)[0]/(0010,0010) becomes
     * (5200,0921)[1]/(2001,{pc}12)[0]
     * (5200,0921)[1]/(2001,{pc}12)
     * (5200,0921)[1]
     * (5200,0921)
     *
     * @param tagPath TagPath to map.
     * @return a list of tagPath where the list contains the tagPaths of all attributes leading up to the provided tagPath.
     */
    public List<TagPath> mapAncestors( TagPath tagPath) {
        List<TagPath> ancestors = new ArrayList<>();
        TagPath parent = tagPath.getParentTagPath();
        while( !parent.isEmpty()) {
            Tag lastTag = parent.getLastTag();
//            if (!(lastTag instanceof TagSequenceWildcard)) {
//                ancestors.add(new TagPath(parent));
//            }
            if( lastTag instanceof TagSequence) {
                parent = parent.getParentTagPath().addTag( ((TagSequence) lastTag).getTag());
                ancestors.add(new TagPath(parent));
            }
            parent = parent.getParentTagPath();
        }
        return ancestors;
    }

    /**
     * Convert a tagPath into a list of tagPath where the list contains the tagPath wildcard for all content.
     *
     * For example, (2001,{pc}12) becomes
     * (2001,{pc}12)/*
     *
     * @param tagPath TagPath to map.
     * @return a list of tagPath where the list contains the tagPath wildcard for all content.
     */
    public List<TagPath> mapChildren( TagPath tagPath) {
        List<TagPath> children = new ArrayList<>();
        Tag lastTag = tagPath.getLastTag();
        if( ! (lastTag instanceof TagSequenceWildcard)) {
            TagPath childTagPath = new TagPath(tagPath).addTag( new TagSequenceWildcard("*"));
            children.add(childTagPath);
        }
        return children;
    }

    /**
     * Convenience class to encapsulate testing a TagPath for existence in a list of TagPath.
     */
    private class ContainedInListFilter {
        List<TagPath> retainTagPathList;
        public ContainedInListFilter(List<TagPath> retainTagPathList) {
            this.retainTagPathList = retainTagPathList;
        }
        public boolean notInList(TagPath tagPath) {
            return retainTagPathList.stream().noneMatch(rtp -> rtp.isMatch(tagPath));
        }
        public boolean inList(TagPath tagPath) {
            return retainTagPathList.stream().anyMatch(rtp -> rtp.isMatch(tagPath));
        }
    }
}