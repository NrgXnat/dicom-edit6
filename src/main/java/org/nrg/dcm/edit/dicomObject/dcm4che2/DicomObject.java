/*
 * DicomEdit: org.nrg.dcm.edit.dicomObject.dcm4che2.DicomObject
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit.dicomObject.dcm4che2;

import org.nrg.dcm.edit.DicomObjectVisitor;
import org.nrg.dcm.edit.Tag;
import org.nrg.dcm.edit.TagPath;
import org.nrg.dcm.edit.TagPrivate;
import org.nrg.dcm.edit.TagPrivateCreator;
import org.nrg.dcm.edit.TagPublic;
import org.nrg.dcm.edit.TagSequence;
import org.nrg.dcm.edit.Value;
import org.nrg.dcm.edit.dicomObject.DicomElementI;
import org.nrg.dcm.edit.dicomObject.DicomObjectI;
import org.dcm4che2.data.BasicDicomObject;
import org.dcm4che2.data.DicomElement;
import org.dcm4che2.data.VR;
import org.dcm4che2.data.VRMap;
import org.dcm4che2.io.DicomInputStream;
import org.dcm4che2.io.DicomOutputStream;
import org.dcm4che2.util.TagUtils;
import org.nrg.dcm.edit.dicomObject.PrivateBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.naming.OperationNotSupportedException;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;

/**
 * This version of DicomObjectI delegates to dcm4che2 DicomObject.
 *
 * Created by drm on 4/11/16.
 */
public class DicomObject implements DicomObjectI {

    private final Logger logger = LoggerFactory.getLogger(DicomObject.class);

    private org.dcm4che2.data.DicomObject dobj;

    public DicomObject() {
        this.dobj = new BasicDicomObject();
    }

    public DicomObject( File f) throws IOException {
        InputStream fin = new FileInputStream( f);
        if (f.getName().endsWith("gz")) {
            fin = new GZIPInputStream(fin);
        }
        DicomInputStream dis = new DicomInputStream(fin);
        dobj = dis.readDicomObject();
    }

    public DicomObject( InputStream is) throws IOException {
        DicomInputStream dis = new DicomInputStream(is);
        dobj = dis.readDicomObject();
    }

    public DicomObject(org.dcm4che2.data.DicomObject dicomObject) {
        this.dobj = dicomObject;
    }


    @Override
    public String getString(TagPath tagPath) {
        String s;

        s = dobj.getString( this.resolve( tagPath));
//        s = dobj.getString( tagPath.getTagsAsArray(), vr);

        return s;
    }

    @Override
    public String getString(int tag) {
        return dobj.getString( tag);
    }

    @Override
    public String getString(int[] tag) {
        return dobj.getString( tag);
    }

    @Override
    public int resolvePrivateTag(int tag, String pvtCreator, boolean create) {
        return dobj.resolveTag(tag, pvtCreator, create);
    }

    @Override
    public void assign(TagPath tagPath, String value) {
        if( tagPath.isSingular()) {
            VRMap vrmap = VRMap.getVRMap();
            int tag = tagPath.getLastTag().asInt();
            VR vr = vrmap.vrOf(tag);

            if( VR.UN == vr) {
                logger.warn("Warning: VR for tag " + TagUtils.toString(tag) + " is unknown. Using VR = UN.");
                vr = VR.UN;
            }
//            dobj.putString( this.resolve(tagPath), vr, value);
            int[] ia = this.resolve(tagPath);
            logger.debug("Assign: " + TagPath.toString(ia) + " = " + value);
            dobj.putBytes( ia, vr, value.getBytes());

        }
        else {
            logger.warn("You can't assign to a tagpath that maps to multiple tags.");
        }
    }

    @Override
    public void assign(int tag, Value value) {
        VRMap vrmap = VRMap.getVRMap();
        VR vr = vrmap.vrOf(tag);

        if( vr == VR.UN) {
            logger.debug("Uh Oh. Assigning value to Dicom element with unknown VR.");
            logger.debug("Using VR = LO for now but fix this.");
            logger.debug("Add an entry in the data dictionary: " + TagUtils.toString(tag));
            vr = VR.LO;
        }
        DicomElement dicomElement = dobj.putString(tag, vr, value.asString());
    }

    @Override
    public void assign(int[] tagPath, Value value) {
        VRMap vrmap = VRMap.getVRMap();
        int tag = tagPath[tagPath.length-1];
        VR vr = vrmap.vrOf(tag);

        org.dcm4che2.data.DicomObject tmpdobj = dobj;
        for( int i = 0; i < tagPath.length - 1; i++) {
            DicomElement element = tmpdobj.get( tagPath[i]);
            if( element == null) {
                element = tmpdobj.putSequence(tagPath[i]);
            }
            org.dcm4che2.data.DicomObject newdobj = element.getDicomObject();
            if( newdobj == null) {
                newdobj = new BasicDicomObject();
                element.addDicomObject( newdobj);
            }
            tmpdobj = newdobj;
        }
        // TODO: Use the right VR.
        if( VR.UN == vr) {
            logger.debug("Warning: VR for tag " + TagUtils.toString(tag) + " is unknown.");
        }
        tmpdobj.putString( tagPath[tagPath.length-1], vr, value.asString());
    }


    @Override
    public void delete(int tag) {
        dobj.remove(tag);
    }

    @Override
    public void delete(int[] tags) {
        dobj.remove(tags);
    }

    @Override
    public void delete( final TagPath tagPathToDelete) {
        if( tagPathToDelete.isSingular()) {
            logger.debug("Delete singular tagPath = " + tagPathToDelete);
            dobj.remove( this.resolve( tagPathToDelete));
        }
        else {
            DicomObjectVisitor deleteVisitor = new DicomObjectVisitor() {
                @Override
                public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
                    logger.debug("Testing " + tagPath + " against " + tagPathToDelete + " with regex " + tagPathToDelete.getRegex());
                    if (tagPathToDelete.isMatch(tagPath)) {
                        logger.debug("Delete tagPath = " + tagPath);
                        dobj.remove( DicomObject.this.resolve(tagPath));
//                        delete_( DicomObject.this.resolve(tagPath));
                    }
                }

                @Override
                public void visitSequenceTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {

                }
            };
            deleteVisitor.visit(this);

//            DicomObjectVisitor deleteEmptyItemVisitor = new DicomObjectVisitor() {
//                @Override
//                public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
//
//                }
//
//                @Override
//                public void visitSequenceTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
//                    for( int i = 0; i < dicomElement.countItems(); i++) {
//                        DicomObjectI dobj = dicomElement.getDicomObject(i);
//                        if( dobj.isEmpty()) {
//                            dicomElement.removeItem( i);
//                        }
//                    }
//                }
//            };
//            deleteEmptyItemVisitor.visit(this);

            deleteEmptyItems( dobj);
        }
    }

    private void deleteEmptyItems(org.dcm4che2.data.DicomObject dicomObject) {
        Iterator<org.dcm4che2.data.DicomElement> it = dicomObject.iterator();
        while( it.hasNext()) {
            DicomElement de = it.next();
            deleteEmptyItems( de);
        }
    }

    private void deleteEmptyItems( DicomElement de) {
        if( de.hasItems()) {
            for( int i = 0; i < de.countItems(); i++) {
                org.dcm4che2.data.DicomObject dicomObject = de.getDicomObject(i);
                if( dicomObject.isEmpty()) {
                    de.removeDicomObject(i);
                }
                else {
                    deleteEmptyItems(dicomObject);
                }
            }
        }
    }

    /**
     * Return a map of all private blocks to all their tags.
     *
     * @param dicomObject
     * @return Return a map of private blocks to all their tags.
     */
    private Map<PrivateBlock, List<Integer>> listPrivateBlocks(org.dcm4che2.data.DicomObject dicomObject) {
        Map<PrivateBlock, List<Integer>> privateBlockTagMap = new HashMap<>();
        for( Iterator<org.dcm4che2.data.DicomElement> it = dicomObject.iterator(); it.hasNext(); ) {
            int tag = it.next().tag();
            if( isPrivateDataElement(tag)) {
                String pvtCreatorID = isPrivateCreatorDataElement(tag)? dicomObject.getString(tag): dicomObject.getPrivateCreator(tag);
                PrivateBlock newPB = new PrivateBlock( tag, pvtCreatorID);
                if( privateBlockTagMap.containsKey(newPB)) {
                    List<Integer> tagList = privateBlockTagMap.get( newPB);
                    tagList.add( tag);
                }
                else {
                    List<Integer> tagList = new ArrayList<>();
                    tagList.add(tag);
                    privateBlockTagMap.put( newPB, tagList);
                }
            }
        }
        return privateBlockTagMap;
    }

    private void deleteEmptyPrivateBlocks( org.dcm4che2.data.DicomObject dicomObject) {
        Map<PrivateBlock, List<Integer>> privateBlockTagMap = listPrivateBlocks( dicomObject);
        for( Iterator<PrivateBlock> it = privateBlockTagMap.keySet().iterator(); it.hasNext(); ) {
            PrivateBlock pb = it.next();
            if( privateBlockTagMap.get(pb).size() == 1 ) {
                int tag = privateBlockTagMap.get(pb).get(0);
                dicomObject.remove( tag);
            }
        }
    }

    public void deleteEmptyPrivateBlocks() {
        deleteEmptyPrivateBlocks( dobj);
    }

    public void addMetaHeader() {
        dobj.putString( 0x00020010, VR.UI, "1.2.840.10008.1.2.1");
    }

    @Override
    public Iterator<DicomElementI> iterator() {
        return new DOIterator();
    }

    private class DOIterator implements Iterator<DicomElementI> {

        Iterator<DicomElement> iterator = dobj.iterator();

        @Override
        public boolean hasNext() {
            return iterator.hasNext();
        }

        @Override
        public DicomElementI next() {
            return new org.nrg.dcm.edit.dicomObject.dcm4che2.DicomElement( iterator.next());
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    public int[] resolve( TagPath tagPath) {
        List<Integer> tagArray = new ArrayList<>();
        org.dcm4che2.data.DicomObject tmpdobj = dobj;

        for( Tag t: tagPath.getTags()) {
            if( t instanceof TagSequence) {
                TagSequence ts = (TagSequence) t;
                Tag tag = ts.getTag();
                if( tag instanceof TagPrivate) {
                    TagPrivate tagPrivate = (TagPrivate) tag;
                    int resolvedTag = tmpdobj.resolveTag(tag.asInt(), tagPrivate.getPvtCreatorID(), true);
                    if( resolvedTag == -1) {
                        DicomElement de = tmpdobj.putSequence( tag.asInt());
                        tmpdobj.putString( tagPrivate.getPvtCreatorIDTag(), VR.LO, tagPrivate.getPvtCreatorID());
                        tmpdobj = de.getDicomObject();
                        resolvedTag = tagPrivate.getPvtCreatorIDTag();
                    }
                    tagArray.add( resolvedTag);
                    tagArray.add( ts.getItemNumberAsInt());
                }
                else if( tag instanceof TagPublic) {
//                    TagPublic tagPublic = (TagPublic) tag;
                    DicomElement de = tmpdobj.get( tag.asInt());
                    if( de == null) {
                        de = tmpdobj.putSequence( tag.asInt());
                        de.addDicomObject(new BasicDicomObject());
                    }
                    tmpdobj = de.getDicomObject();
                    tagArray.add( tag.asInt());
                    tagArray.add( ts.getItemNumberAsInt());
                }
            }
            else if( t instanceof TagPublic) {
                tagArray.add( t.asInt());
            }
            else if( t instanceof TagPrivate) {
                TagPrivate tagPrivate = (TagPrivate) t;
                int resolvedTag = tmpdobj.resolveTag(t.asInt(), tagPrivate.getPvtCreatorID(), true);
                if( resolvedTag == -1) {
                    tmpdobj.putString( tagPrivate.getPvtCreatorIDTag(), VR.LO, tagPrivate.getPvtCreatorID());
                    resolvedTag = tagPrivate.getPvtCreatorIDTag();
                }
                tagArray.add( resolvedTag);
            }
            else if( t instanceof TagPrivateCreator) {
                TagPrivateCreator tpc = (TagPrivateCreator) t;
                int resolvedTag = tmpdobj.resolveTag(t.asInt(), tpc.getPvtCreatorID(), false);
                tagArray.add( resolvedTag);
            }
            else {
                // TODO: Need good logging here.  Or die?
                logger.debug("Error resolving tag of unimplemented type: " + t);
            }
        }

//        int[] array = tagArray.stream().mapToInt(i->i).toArray();
        int[] array = TagPath.copyListToArray( tagArray);
        return array;
    }

    /**
     * Add the provided string value to the private tag.
     *
     * For a tag of form 0xggggbbee, putString ignores bb and "does the right thing", creating the private creator
     * ID element if needed and then puts the tag in the right block.
     *
     * Convenient for creating test DICOM objects.
     *
     * @param tag
     * @param pvtCreatorID
     * @param value
     * @return
     */
    public int putString( int tag, String pvtCreatorID, String value) {
        int t = dobj.resolveTag( tag, pvtCreatorID, true);
        // TODO: use right VR.
        dobj.putString( t, VR.LO, value);
        return t;
    }

    public void putString( int[] tags, String s ) {
        dobj.putString( tags, VR.LO, s);
    }

    public void putString( int tag, String s ) {
        dobj.putString( tag, VR.LO, s);
    }

    public void removeTag( int tag) {
        dobj.remove(tag);
    }

    public void removePvtTag( int tag, String pvtCreatorID ) {
        dobj.remove( dobj.resolveTag( tag, pvtCreatorID));
    }

    public String toString() {
        return dobj.toString();
    }

    @Override
    public void write(OutputStream os) throws IOException {
        try (DicomOutputStream out = new DicomOutputStream( os)){
            out.writeDicomFile( dobj);
            logger.debug( dobj.toString());
        }
    }

    @Override
    public boolean contains( int tag) {
        return dobj.contains(tag);
    }

    /**
     * return true if an element exists at the tagpath.
     *
     * Handy for unit tests.
     *
     * @param tagArray
     * @return
     */
    public boolean contains( int[] tagArray) {
        return (dobj.get(tagArray) == null)? false: true;
    }

    @Override
    public String getPrivateCreator(int t) {
        return dobj.getPrivateCreator(t);
    }

    @Override
    public boolean isSequenceElement( int t) {
        return dobj.get(t).hasItems();
    }

    @Override
    public boolean isEmpty() {
        return dobj.isEmpty();
    }

    static public boolean isPrivateDataElement(int tag) {
        return (tag & 0x00010000) != 0;
    }

    static public boolean isPrivateCreatorDataElement(int tag) {
        return (tag & 0x00010000) != 0 && (tag & 0x0000ff00) == 0;
    }

    public static void main(String[] args) {
        try {
            File fin = new File("/home/drm/projects/nrg/testdata/set0/900-00-5303/study1/series1/000000.dcm");
            DicomObjectI dobj = new DicomObject( fin);
            TagPath tp = (new TagPath()).addTag( new TagPublic( "0010", "0010"));
            dobj.delete( tp);
        }
        catch( IOException e) {
            e.printStackTrace();
        }
    }

    public void deleteAllPrivateTags() {
        deleteAllPrivateTags( dobj);
    }

    private void deleteAllPrivateTags(org.dcm4che2.data.DicomObject dicomObject) {

        for( Iterator<DicomElement> it = dicomObject.datasetIterator(); it.hasNext();) {
            DicomElement de = it.next();
            if( isPrivateDataElement( de.tag())) {
                dobj.remove(de.tag());
            }
            else if( de.hasItems()) {
                for( int i = 0; i < de.countItems(); i++) {
                    deleteAllPrivateTags( de.getDicomObject(i));
                }
            }

        }
    }

}
