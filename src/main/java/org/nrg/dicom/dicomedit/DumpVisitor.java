/*
 * DicomEdit: DumpVisitor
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

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Created by drm on 7/29/16.
 */
public class DumpVisitor extends DicomObjectVisitor {
    private DicomObject rootDicomObject;
    private PrintStream ps;

    public DumpVisitor(DicomObjectI rootDicomObject, PrintStream ps) {
        this.rootDicomObject = (DicomObject) rootDicomObject;
        this.ps = ps;
    }

    public void visitTag( TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
        ps.println(  tagPath.toString() + " Value = " + rootDicomObject.getString( tagPath));
    }

    public void visitSequenceTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
        ps.println( tagPath.toString());
    }

    public static void main(String[] args) {
        try {
            File fin = new File("/home/drm/projects/nrg/testdata/set0/900-00-5303/study1/series1/000000.dcm");
            DicomObjectI dobj = new DicomObject( fin);
            DumpVisitor visitor = new DumpVisitor( (DicomObjectI) dobj, System.out);
            visitor.visit( dobj);
        }
        catch( IOException e) {
            e.printStackTrace();
        }
    }
}
