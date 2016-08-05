package edu.wustl.mir.nrg;

import edu.wustl.mir.nrg.dicomObject.DicomElementI;
import edu.wustl.mir.nrg.dicomObject.DicomObjectI;
import edu.wustl.mir.nrg.dicomObject.dcm4che2.DicomObject;

import java.io.File;
import java.io.IOException;

/**
 * Created by drm on 7/29/16.
 */
public class PrintVisitor extends DicomObjectVisitor {

    public void visitTag( TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
        System.out.println( "Tag: " + tagPath.toString() + " Value = " + dicomObject.getString(tagPath.getTags().get(tagPath.size()-1).asInt()));
    }

    public void visitSequenceTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
        System.out.println( "SequenceTag: " + tagPath.toString());
    }

    public static void main(String[] args) {
        try {
            File fin = new File("/home/drm/projects/nrg/testdata/set0/900-00-5303/study1/series1/000000.dcm");
            DicomObjectI dobj = new DicomObject( fin);
            PrintVisitor visitor = new PrintVisitor();
            visitor.visit( dobj);
        }
        catch( IOException e) {
            e.printStackTrace();
        }
    }
}
