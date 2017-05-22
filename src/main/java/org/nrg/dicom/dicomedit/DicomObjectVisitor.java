/*
 * DicomEdit: DicomObjectVisitor
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.nrg.dicom.dicomedit.dicomObject.DicomElementI;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;

/**
 * Created by drm on 7/29/16.
 */
public abstract class DicomObjectVisitor {

    public void visit( DicomObjectI dicomObject) {
        visit( new TagPath(), dicomObject);
    }

    public void visit(TagPath tpContext, DicomObjectI dicomObject) {
        Iterator<DicomElementI> iterator = dicomObject.iterator();
        DicomElementI de;
        while( iterator.hasNext()) {
            de = iterator.next();
            visit( tpContext, de, dicomObject);
        }
    }

    public void visit( TagPath tpContext, DicomElementI dicomElement, DicomObjectI parentDicomObject) {
        int t = dicomElement.tag();

        Tag tag;
        if (DicomObject.isPrivateDataElement(t)) {
            String pvtCreatorID;
            if (DicomObject.isPrivateCreatorDataElement(t)) {
                pvtCreatorID = parentDicomObject.getString(t);
//                tag = new TagPrivate( t, pvtCreatorID);
                tag = new TagPrivateCreator(t, pvtCreatorID);
            } else {
                pvtCreatorID = parentDicomObject.getPrivateCreator(t);
                tag = new TagPrivate(t, pvtCreatorID);
            }
        } else {
            tag = new TagPublic(t);
        }

        if( dicomElement.hasItems()) {

            visitSequenceTag( (new TagPath(tpContext)).addTag(tag), dicomElement, parentDicomObject);

            for( int i = 0; i < dicomElement.countItems(); i++) {
                Tag tagSequence = new TagSequence( tag, i);
                visit( (new TagPath(tpContext)).addTag(tagSequence), dicomElement.getDicomObject(i));
            }
        }
        else {
            visitTag( (new TagPath(tpContext)).addTag(tag), dicomElement, parentDicomObject);
        }
    }

    public abstract void visitTag( TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject);

    public abstract void visitSequenceTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject);

    public static void main(String[] args) {
        try {
            File fin = new File("/home/drm/projects/nrg/testdata/set0/900-00-5303/study1/series1/000000.dcm");
            DicomObjectI dobj = new DicomObject( fin);
            DicomObjectVisitor visitor = new DicomObjectVisitor() {

                @Override
                public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
                    logger.info( "Tag: " + tagPath.toString() + " Value = " + dicomObject.getString( tagPath.getLastTag().asInt()));
                }

                @Override
                public void visitSequenceTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
                    logger.info( "SequenceTag: " + tagPath.toString());
                }
            };
            visitor.visit( dobj);
        }
        catch( IOException e) {
            e.printStackTrace();
        }

    }

    private static final Logger logger = LoggerFactory.getLogger( DicomObjectVisitor.class);
}
