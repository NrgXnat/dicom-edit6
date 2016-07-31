package edu.wustl.mir.nrg;

import org.dcm4che2.data.DicomElement;
import org.dcm4che2.data.DicomObject;
import org.dcm4che2.io.DicomInputStream;
import org.dcm4che2.util.TagUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Created by drm on 7/29/16.
 */
public class PrintVisitor {

    public void visit( DicomObject dicomObject) {
        visit( new TagPath(), dicomObject);
    }

    public void visit(TagPath tpContext, DicomObject dicomObject) {
        Iterator<DicomElement> iterator = dicomObject.iterator();
        DicomElement de;
        while( iterator.hasNext()) {
            de = iterator.next();
            visit( tpContext, de, dicomObject);
        }
    }

    public void visit( TagPath tpContext, DicomElement dicomElement, DicomObject parentDicomObject) {
        int t = dicomElement.tag();
        Tag tag;
        if(TagUtils.isPrivateDataElement( t)) {
            String pvtCreatorID;
            if( TagUtils.isPrivateCreatorDataElement( t)) {
                pvtCreatorID = parentDicomObject.getString( t);
//                tag = new TagPrivate( t, pvtCreatorID);
                tag = new TagPrivateCreator(t, pvtCreatorID);
            }
            else {
                pvtCreatorID = parentDicomObject.getPrivateCreator( t);
                tag = new TagPrivate( t, pvtCreatorID);
            }
        }
        else {
            tag = new TagPublic( t);
        }

//        run( tpContext, dicomElement, parentDicomObject);
        if( dicomElement.hasItems()) {
            for( int i = 0; i < dicomElement.countItems(); i++) {
                Tag tagSequence = new TagSequence( tag, i);
//                tpContext.addTag( tagSequence);
//                visit( tpContext, dicomElement.getDicomObject(i));
                visit( (new TagPath(tpContext)).addTag(tagSequence), dicomElement.getDicomObject(i));
            }
        }
        else {
//            System.out.println( tpContext.toString() + tag.toString());
            run( tpContext, dicomElement, parentDicomObject);
        }
    }

    public void run( TagPath tagPath, DicomElement dicomElement, DicomObject dicomObject) {
        System.out.println( tagPath);
    }

    public static void main(String[] args) {
        try {
            File fin = new File("/home/drm/projects/nrg/testdata/set0/900-00-5303/study1/series1/000000.dcm");
            DicomInputStream dis = new DicomInputStream(fin);
            DicomObject dobj = dis.readDicomObject();
            PrintVisitor visitor = new PrintVisitor();
            visitor.visit( dobj);
        }
        catch( IOException e) {
            e.printStackTrace();
        }

    }
}
