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

import javax.naming.OperationNotSupportedException;
import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.zip.GZIPInputStream;

/**
 * This version of DicomObjectI delegates to dcm4che2 DicomObject.
 *
 * Created by drm on 4/11/16.
 */
public class DicomObject implements DicomObjectI {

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
    public Iterator<DicomElementI> iterator() {
        return new DOIterator();
    }

    public class DOIterator implements Iterator<DicomElementI> {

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

    @Override
    public void assign(int tag, Value value) {
        VRMap vrmap = VRMap.getVRMap();
        VR vr = vrmap.vrOf(tag);

        if( vr == VR.UN) {
            System.out.println("Uh Oh. Assigning value to Dicom element with unknown VR.");
            System.out.println("Using VR = LO for now but fix this.");
            System.out.println("Add an entry in the data dictionary: " + TagUtils.toString(tag));
            vr = VR.LO;
        }
        DicomElement dicomElement = dobj.putString(tag, vr, value.asString());
    }

    @Override
    public void assign(String tag, Value value) {

    }

    @Override
    public void assign(int[] tagPath, Value value) {
        VRMap vrmap = VRMap.getVRMap();
        VR vr = vrmap.vrOf(tagPath[tagPath.length-1]);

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
        tmpdobj.putString( tagPath[tagPath.length-1], VR.LO, value.asString());
    }

//    public int[] resolveTagPath( TagPath tp) {
//        int[] tags = new int[tp.size()];
//        for( Tag t: tp.getTags()) {
//            if( t instanceof TagSequence) {
//                DicomElement de = tmpdobj.get( ((TagSequence) t).getTag().);
//            }
//        }
//
//    }

//    @Override
//    public void assign(TagPath tagPath, String value) {
//        if( tagPath.isSingular()) {
//            VRMap vrmap = VRMap.getVRMap();
////        VR vr = vrmap.vrOf(tagPath[tagPath.length-1]);
//
//            org.dcm4che2.data.DicomObject tmpdobj = dobj;
//            for( Tag t: tagPath.getTags()) {
//                if( t instanceof TagSequence) {
//                    DicomElement de = tmpdobj.get( ((TagSequence) t).getTag().asInt());
//                }
//            }
//            for (int i = 0; i < tagPath.size() - 1; i++) {
//                DicomElement element = tmpdobj.get( tmpdobj.get(i));
//                if (element == null) {
//                    element = tmpdobj.putSequence(tagPath[i]);
//                }
//                org.dcm4che2.data.DicomObject newdobj = element.getDicomObject();
//                if (newdobj == null) {
//                    newdobj = new BasicDicomObject();
//                    element.addDicomObject(newdobj);
//                }
//                tmpdobj = newdobj;
//            }
//            // TODO: Use the right VR.
//            tmpdobj.putString(tagPath[tagPath.size() - 1], VR.LO, value.asString());
//        }
//        else {
//            System.out.println("You can't assign to a tagpath that maps to multiple tags.");
//        }
//    }

    @Override
    public void assign(TagPath tagPath, String value) {
        if( tagPath.isSingular()) {
            VRMap vrmap = VRMap.getVRMap();

            // TODO: Use the right VR.
//            dobj.putString( tagPath.getTagsAsArray(), VR.LO, value);
            dobj.putString( this.resolve(tagPath), VR.LO, value);

        }
        else {
            System.out.println("You can't assign to a tagpath that maps to multiple tags.");
        }
    }

    /**
     * Add the provided string value to the private tag.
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
                System.out.println("Error resolving tag of unimplemented type: " + t);
            }
        }

//        int[] array = tagArray.stream().mapToInt(i->i).toArray();
        int[] array = TagPath.copyListToArray( tagArray);
        return array;
    }

    @Override
    public String getString(TagPath tagPath) {
        String s;

//        s = dobj.getString( tagPath.getTagsAsArray());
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

    public void putString( int[] tags, String s ) {
        dobj.putString( tags, VR.LO, s);
    }

    @Override
    public int resolvePrivateTag(int tag, String pvtCreator, boolean create) {
        return dobj.resolveTag(tag, pvtCreator, create);
    }

    private int resolveTag( Tag tag) {
        if( tag instanceof TagPublic) {
            return ((TagPublic) tag).asInt();
        }
        else if( tag instanceof TagPrivate) {
            int t = Integer.parseInt( ((TagPrivate) tag).getGroup() + ((TagPrivate) tag).getElement(), 16);
            return resolvePrivateTag( t, ((TagPrivate) tag).getPvtCreatorID(), true);
        }
        else {
            throw new IllegalArgumentException("Can not resolve tag of unknown type: " + tag);
        }
    }

//    private DicomElement resolveTagPath( Tag tag) {
//        org.dcm4che2.data.DicomObject tmpdobj = dobj;
//        if( tag instanceof TagPublic) {
//            return tmpdobj.get( ((TagPublic) tag).asInt());
//        }
//        else if( tag instanceof TagPrivate) {
//            int t = Integer.parseInt( ((TagPrivate) tag).getGroup() + ((TagPrivate) tag).getElement(), 16);
//            t = tmpdobj.resolveTag( t, ((TagPrivate) tag).getPvtCreatorID(), true);
//            return tmpdobj.get(t);
//        }
//        else if( tag instanceof TagSequence) {
//            DicomElement de = tmpdobj.get( ((TagSequence) tag).asInt());
//            tmpdobj = de.getDicomObject();
//        }
//        else {
//            throw new IllegalArgumentException("Can not resolve tag of unknown type: " + tag);
//        }
//    }

    private DicomElement resolveTagPath( TagPath tagPath) {
        org.dcm4che2.data.DicomObject tmpdobj = dobj;
        for (int i = 0; i < tagPath.size() - 1; i++) {
            TagSequence ts = (TagSequence) tagPath.getTags().get(i);
            DicomElement element = tmpdobj.get( ts.asInt());
            if (element == null) {
                element = tmpdobj.putSequence( ts.asInt());
            }
            org.dcm4che2.data.DicomObject newdobj = element.getDicomObject(Integer.parseInt( ts.getItemNumber()));
            if (newdobj == null) {
                newdobj = new BasicDicomObject();
                element.addDicomObject(newdobj);
            }
            tmpdobj = newdobj;
        }
        Tag tag = tagPath.getTags().get( tagPath.size()-1);
        DicomElement de;
        if( tag instanceof TagPublic) {
            return tmpdobj.get( ((TagPublic) tag).asInt());
        }
        else if( tag instanceof TagPrivate) {
            int t = Integer.parseInt( ((TagPrivate) tag).getGroup() + ((TagPrivate) tag).getElement(), 16);
            t = tmpdobj.resolveTag( t, ((TagPrivate) tag).getPvtCreatorID(), true);
            return tmpdobj.get(t);
        }
        else if( tag instanceof TagSequence) {
            de = tmpdobj.get( ((TagSequence) tag).asInt());
            tmpdobj = de.getDicomObject();
        }
        else {
            throw new IllegalArgumentException("Can not resolve tag of unknown type: " + tag);
        }
        return de;
    }


//    @Override
//    public int createPrivateTag(int tag, String pvtCreator) {
//        return dobj.resolveTag(tag, pvtCreator, true);
//    }

//    @Override
//    public void delete(int[] tags) {
//        org.dcm4che2.data.DicomObject tmpdobj = dobj;
//        DicomElement el = tmpdobj.get(tags[0]);
//        int tag = 0;
//        for( int i = 1; i < tags.length; i++) {
//            if( el == null) return;
//            el = getElement( el, tags[i]);
//            tag = tags[i];
//        }
//        el.getDicomObject().remove(tag);
//    }

    @Override
    public void delete(int[] tags) {
        dobj.remove(tags);
    }

    @Override
    public void delete( final TagPath tagPathToDelete) {
        if( tagPathToDelete.isSingular()) {
            System.out.println("Delete singular tagPath = " + tagPathToDelete);
            dobj.remove( this.resolve( tagPathToDelete));
        }
        else {
            DicomObjectVisitor deleteVisitor = new DicomObjectVisitor() {
                @Override
                public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
//                    System.out.println("Testing " + tagPath + " against " + tagPathToDelete);
                    if (tagPathToDelete.isMatch(tagPath)) {
                        System.out.println("Delete tagPath = " + tagPath);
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

    private void delete_( int[] ta) {
        dobj.remove( ta);
        if( ta.length > 3) {
            int[] sta = Arrays.copyOfRange(ta, 0, ta.length - 2);
            DicomElement de = dobj.get(sta);
            org.dcm4che2.data.DicomObject containingDO = de.getDicomObject(ta[ta.length - 2]);
            if (containingDO.isEmpty()) {
//                de.removeDicomObject(ta[ta.length - 2]);
                de.removeDicomObject( containingDO);
            }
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

    public List<TagPath> getAllPaths(org.dcm4che2.data.DicomObject d) {
        List<TagPath> paths = new ArrayList<>();

        Iterator<DicomElement> iterator = d.iterator();
        DicomElement de;
        while( (de = iterator.next()) != null) {
            TagPath tp = new TagPath();
            if( de.hasItems()) {
                for( int i = 0; i < de.countItems(); i++) {
//                    tp.addTags( getAllPaths( de.getDicomObject(i)));
                }
            }
            else {
                if( TagUtils.isPrivateDataElement( de.tag())) {
//                    Tag t = new TagPrivate(de.)
                }
            }


        }

        return paths;
    }

    /**
     * Get matching element contained in sequence element or null.
     * A sequence element can contain multiple dicomObjects (items) so search them all.
     *
     * @param seqElement
     * @param tag
     * @return
     */
    private DicomElement getElement( DicomElement seqElement, int tag) {
        org.dcm4che2.data.DicomObject tmpdobj = null;
        if( seqElement != null && seqElement.hasItems()) {
            int itemCount = seqElement.countItems();
            for( int j = 0; j < itemCount; j++) {
                tmpdobj = seqElement.getDicomObject(j);
                if( tmpdobj.contains(tag)) {
                    return tmpdobj.get(tag);
                }
            }
        }
        return null;
    }

    @Override
    public void delete(int tag) {
        dobj.remove(tag);
    }

    public String toString() {
        return dobj.toString();
    }

    @Override
    public void write(OutputStream os) throws IOException {
        try (DicomOutputStream out = new DicomOutputStream( os)){
            out.writeDicomFile( dobj);
            System.out.println( dobj);
        }
    }

    public void dump( OutputStream os) {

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
    public List<String> getTagPaths() {
        return null;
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

}
