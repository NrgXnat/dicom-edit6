package edu.wustl.mir.nrg.dicomObject.dcm4che2;

import edu.wustl.mir.nrg.Value;
import edu.wustl.mir.nrg.dicomObject.DicomObjectI;
import org.dcm4che2.data.BasicDicomObject;
import org.dcm4che2.data.DicomElement;
import org.dcm4che2.data.VR;
import org.dcm4che2.data.VRMap;
import org.dcm4che2.io.DicomInputStream;
import org.dcm4che2.io.DicomOutputStream;
import org.dcm4che2.util.TagUtils;

import java.io.*;
import java.util.zip.GZIPInputStream;

/**
 * This version of DicomObjectI delegates to dcm4che2 DicomObject.
 *
 * Created by drm on 4/11/16.
 */
public class DicomObject implements DicomObjectI {

    private org.dcm4che2.data.DicomObject dobj;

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

//    @Override
//    public void assign(int[] tagPath, Value value) {
//        VRMap vrmap = VRMap.getVRMap();
//        VR vr = vrmap.vrOf(tagPath[tagPath.length-1]);
//
//        org.dcm4che2.data.DicomObject tmpdobj = dobj;
//        for( int i = 0; i < tagPath.length - 1; i++) {
//            DicomElement element = tmpdobj.putSequence(tagPath[i]);
//            org.dcm4che2.data.DicomObject foo = element.getDicomObject();
//            org.dcm4che2.data.DicomObject newdobj = new BasicDicomObject();
//            element.addDicomObject( newdobj);
//            tmpdobj = newdobj;
//        }
//        tmpdobj.putString( tagPath[tagPath.length-1], VR.LO, value.asString());
//    }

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
        tmpdobj.putString( tagPath[tagPath.length-1], VR.LO, value.asString());
    }

    @Override
    public String getString(int tag) {
        return dobj.getString( tag);
    }

    @Override
    public int resolvePrivateTag(int tag, String pvtCreator, boolean create) {
        return dobj.resolveTag(tag, pvtCreator, create);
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
        org.dcm4che2.data.DicomObject tmpdobj = dobj;
        DicomElement el = tmpdobj.get(tags[0]);
        int tag = 0;
        for( int i = 1; i < tags.length; i++) {
            tmpdobj = getDO( el, tags[i]);
            if( tmpdobj != null) {
                el = tmpdobj.get(tags[i]);
                tag = tags[i];
            }
            else {
                System.out.println("Delete failed to find tag." );
                return;
            }
        }
        tmpdobj.remove(tag);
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

    /**
     * Get the DicomObject in the seqElement that contains the tag.
     *
     * @param seqElement
     * @param tag
     * @return
     */
    private org.dcm4che2.data.DicomObject getDO( DicomElement seqElement, int tag) {
        org.dcm4che2.data.DicomObject tmpdobj;
        if( seqElement != null && seqElement.hasItems()) {
            int itemCount = seqElement.countItems();
            for( int j = 0; j < itemCount; j++) {
                tmpdobj = seqElement.getDicomObject(j);
                if( tmpdobj.contains(tag)) {
                    return tmpdobj;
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

    @Override
    public boolean contains( int tag) {
        return dobj.contains(tag);
    }
}
