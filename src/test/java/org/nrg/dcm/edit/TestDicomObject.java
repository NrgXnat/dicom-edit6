/*
 * DicomEdit: org.nrg.dcm.edit.TestVRs
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit;

import org.dcm4che2.data.*;
import org.dcm4che2.data.Tag;
import org.dcm4che2.util.TagUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.nrg.dcm.edit.dicomObject.DicomObjectI;
import org.nrg.dcm.edit.dicomObject.dcm4che2.DicomObject;

import java.io.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Run tests on dcm4che2 implementation of DicomObjectI interface.
 **
 */
public class TestDicomObject {

    @Test
    public void testEmptyConstructor() throws IOException {
        DicomObjectI dicomObjectI = new DicomObject();
    }

    @Test
    public void testFileConstructor() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);
    }

    @Test
    public void testGetUIDfromIntTag() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        String s = dicomObjectI.getString( org.dcm4che2.data.Tag.StudyInstanceUID);

        assertEquals( s, "1.3.12.2.1107.5.2.32.35177.30000006121218324675000000034");
    }

    @Test
    public void testGetFloatFromTagPath() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        TagPath tp = new TagPath();
        tp.addTag( new TagPublic( Tag.SAR));
        String s = dicomObjectI.getString( tp);

        assertEquals( s, "0.07360927401803");
    }

    @Test
    public void testGetMultivaluedFloatFromTagPath() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        TagPath tp = new TagPath();
        tp.addTag( new TagPublic( Tag.ImagePositionPatient));
        String s = dicomObjectI.getString( tp);

        assertEquals( s, "-67.184784952598\\-167.44676099425\\40.821525786976");
    }

    @Test
    public void testGetMissingValueFromTagPath() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        TagPath tp = new TagPath();
        tp.addTag( new TagPublic( Tag.PatientAddress));
        String s = dicomObjectI.getString( tp);

        assertNull( s);
    }

    @Test
    public void testGetEmptyValueFromTagPath() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        TagPath tp = new TagPath();
        tp.addTag( new TagPublic( Tag.ReferringPhysicianName));
        String s = dicomObjectI.getString( tp);

        assertTrue( s.isEmpty());
    }

    @Test(expected = NumberFormatException.class)
    public void testGetValueFromNonSingularTagPath() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        TagPath tp = new TagPath();
        tp.addTag( new TagPublic( "0010", "00xx" ));
        String s = dicomObjectI.getString( tp);
    }

    @Test
    public void testResolvePrivateTag_Normal() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        int tag = 0x00190008;
        int rt = dicomObjectI.resolvePrivateTag(tag, "SIEMENS MR HEADER", false);

        assertEquals( rt, 0x00191008);
    }

    @Test
    public void testResolvePrivateTag_NoPvtCreatorID() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        int tag = 0x00190008;
        int rt = dicomObjectI.resolvePrivateTag(tag, "FAKE", false);

        assertEquals( rt, -1);
    }

    @Test
    public void testResolvePrivateTag_createPreexistingTag() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        int tag = 0x00191008;
        String s = dicomObjectI.getString( tag);
        assertEquals( s, "IMAGE NUM 4");

        int rt = dicomObjectI.resolvePrivateTag(tag, "SIEMENS MR HEADER", true);
        s = dicomObjectI.getString( rt);
        assertEquals( s, "IMAGE NUM 4");
    }

    @Test
    public void testResolvePrivateTag_createMissingTag() throws IOException {
        File f = new File("src/test/resources/dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz");
        DicomObjectI dicomObjectI = new DicomObject(f);

        int tag = 0x00191007;
        String s = dicomObjectI.getString( tag);
        assertNull( s);

        int rt = dicomObjectI.resolvePrivateTag(tag, "SIEMENS MR HEADER", true);
        s = dicomObjectI.getString( rt);

        assertNull( s);

        dicomObjectI.assign( rt, new Value(""));
        s = dicomObjectI.getString( rt);
        assertEquals( s, "");
    }

}
