/*
 * DicomEdit: TestFunctions
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import org.junit.Test;
import org.nrg.dicom.dicomedit.BaseScriptApplicator;
import org.nrg.dicom.dicomedit.RestrictedScriptApplicator;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.test.workers.resources.ResourceManager;

import java.io.ByteArrayInputStream;
import java.io.File;

import static org.junit.Assert.*;

/**
 * Run tests of CT private-tag profile on data with many tag configurations.
 *
 */
public class TestProcessPrivateTagsELSCINT1 {

    private static final ResourceManager _resourceManager = ResourceManager.getInstance();
    private static final File FILE4 = _resourceManager.getTestResourceFile("dicom/1.2.840.113717.2.21733635.1-3-2-7b04bw.dcm");
//    private static final File FILE4 = _resourceManager.getTestResourceFile("short.dcm");

    /**
     * This data is created to mimic actual CT data.
     *
     * Normal private tags with creator IDs
     * Private tags without creator IDs
     * Private sequence tag with creator ID containing private tags and private sequence tags without creator IDs.
     *
     */
    @Test
    public void testELSCINT1CT() {

        try {
            String script = "processPrivateTags[ \"CT-profile\"]";
//            String script = "- (0008,0066)[0]/(0010,0020)[0]/(0010,0011)";

            final DicomObjectI src_dobj = createTestObject();

//            assertEquals(src_dobj.getString(MODALITY), "CT");
//            assertTrue( src_dobj.contains(PATIENT_NAME));
//            assertTrue( src_dobj.contains(SEQ1_1));
//            assertTrue( src_dobj.contains(SEQ1_2));
//            assertTrue( src_dobj.contains(SEQ1_SEQ1_1));
//            assertTrue( src_dobj.contains(SEQ1_SEQ1_2));
//            assertTrue( src_dobj.contains(SPI_RELEASE_1_ID9));
//            assertTrue( src_dobj.contains(EMAGEON_STUDY_HOME_ID));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_ID));
//            assertTrue( src_dobj.contains(SPI_RELEASE_1_ID9));
//            assertTrue( src_dobj.contains(EMAGEON_STUDY_HOME_ID));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_ID));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_00));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_13));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15_16));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15_17));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15_18));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15_19));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_01));
//            assertTrue( src_dobj.contains(orphan0));
//            assertTrue( src_dobj.contains(orphan2));
//            assertTrue( src_dobj.contains(SPI_RELEASE_1_ID11));
//            assertTrue( src_dobj.contains(SPI_RELEASE_1_ID11_10));
//            assertTrue( src_dobj.contains(SIEMENS_MEDCOM_HEADER_ID29));
//            assertTrue( src_dobj.contains(SIEMENS_MEDCOM_OOG_ID29));
//            assertTrue( src_dobj.contains(SIEMENS_MEDCOM_OOG_ID29_08));
//            assertTrue( src_dobj.contains(SIEMENS_MEDCOM_OOG_ID29_09));
//            assertTrue( src_dobj.contains(SIEMENS_MEDCOM_OOG_ID29_10));
//            assertTrue( src_dobj.contains(SIENET_ID91));
//            assertTrue( src_dobj.contains(SIENET_ID91_20));
//            assertTrue( src_dobj.contains(SIENET_ID95));
//            assertTrue( src_dobj.contains(SIENET_ID95_10));
//            assertTrue( src_dobj.contains(SIENET_ID97));
//            assertTrue( src_dobj.contains(SIENET_ID97_03));
//            assertTrue( src_dobj.contains(SIENET_ID99));
//            assertTrue( src_dobj.contains(SIENET_ID99_02));
//            assertTrue( src_dobj.contains(SIENET_ID99_05));
            assertTrue( src_dobj.contains(ELSCINT1_E1_ID));
            assertTrue( src_dobj.contains(ELSCINT1_E1_01));

            final RestrictedScriptApplicator sa = new BaseScriptApplicator(  bytes(script));
            final DicomObjectI result_dobj = sa.apply(src_dobj);

//            assertEquals(src_dobj.getString(MODALITY), "CT");
//            assertTrue( src_dobj.contains(PATIENT_NAME));
//            assertTrue( src_dobj.contains(SEQ1_1));
//            assertTrue( src_dobj.contains(SEQ1_2));
//            assertTrue( src_dobj.contains(SEQ1_SEQ1_1));
//            assertTrue( src_dobj.contains(SEQ1_SEQ1_2));
//            assertTrue( src_dobj.contains(SPI_RELEASE_1_ID9));
//            assertTrue( src_dobj.contains(EMAGEON_STUDY_HOME_ID));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_ID));
//            assertTrue( src_dobj.contains(SPI_RELEASE_1_ID9));
//            assertTrue( src_dobj.contains(EMAGEON_STUDY_HOME_ID));
//            assertTrue( src_dobj.contains(EMAGEON_JPEG2K_INFO_ID));
//            assertFalse( src_dobj.contains(EMAGEON_JPEG2K_INFO_00));
//            assertFalse( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_13));
//            assertFalse( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15));
//            assertFalse( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15_16));
//            assertFalse( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15_17));
//            assertFalse( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15_18));
//            assertFalse( src_dobj.contains(EMAGEON_JPEG2K_INFO_00_15_19));
//            assertFalse( src_dobj.contains(EMAGEON_JPEG2K_INFO_01));
//            assertFalse( src_dobj.contains(orphan0));
//            assertFalse( src_dobj.contains(orphan2));
//            assertTrue( src_dobj.contains(SPI_RELEASE_1_ID11));
//            assertFalse( src_dobj.contains(SPI_RELEASE_1_ID11_10));
//            assertTrue( src_dobj.contains(SIEMENS_MEDCOM_HEADER_ID29));
//            assertTrue( src_dobj.contains(SIEMENS_MEDCOM_OOG_ID29));
//            assertFalse( src_dobj.contains(SIEMENS_MEDCOM_OOG_ID29_08));
//            assertFalse( src_dobj.contains(SIEMENS_MEDCOM_OOG_ID29_09));
//            assertFalse( src_dobj.contains(SIEMENS_MEDCOM_OOG_ID29_10));
//            assertTrue( src_dobj.contains(SIENET_ID91));
//            assertFalse( src_dobj.contains(SIENET_ID91_20));
//            assertTrue( src_dobj.contains(SIENET_ID95));
//            assertFalse( src_dobj.contains(SIENET_ID95_10));
//            assertTrue( src_dobj.contains(SIENET_ID97));
//            assertFalse( src_dobj.contains(SIENET_ID97_03));
//            assertTrue( src_dobj.contains(SIENET_ID99));
//            assertFalse( src_dobj.contains(SIENET_ID99_02));
//            assertFalse( src_dobj.contains(SIENET_ID99_05));

            assertTrue( src_dobj.contains(ELSCINT1_E1_ID));
            assertTrue( src_dobj.contains(ELSCINT1_E1_01));

        }
        catch( Exception e) {
            e.printStackTrace();
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

    private DicomObjectI createTestObject() {
        final DicomObjectI src_dobj = DicomObjectFactory.newInstance();

//        src_dobj.putString( MODALITY, "CT");
//        src_dobj.putString( PATIENT_NAME, "PATIENT_NAME");
//        src_dobj.putString( SEQ1_1, "SEQ1_1");
//        src_dobj.putString( SEQ1_2, "SEQ1_2");
//        src_dobj.putString( SEQ1_SEQ1_1, "SEQ1_SEQ1_1");
//        src_dobj.putString( SEQ1_SEQ1_2, "SEQ1_SEQ1_2");
//
//        src_dobj.putString( SPI_RELEASE_1_ID9, "SPI RELEASE 1");
//        src_dobj.putString( EMAGEON_STUDY_HOME_ID, "EMAGEON STUDY HOME");
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_ID, "EMAGEON JPEG2K INFO");
//
//        src_dobj.putString( SPI_RELEASE_1_ID9, "SPI RELEASE 1");
//        src_dobj.putString( EMAGEON_STUDY_HOME_ID, "EMAGEON STUDY HOME");
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_ID, "EMAGEON JPEG2K INFO");
//
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_00, "EMAGEON_JPEG2K_INFO_00");
//
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_13, "EMAGEON_JPEG2K_INFO_00_13");
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15, "EMAGEON_JPEG2K_INFO_00_15");
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15_16, "EMAGEON_JPEG2K_INFO_00_15_16");
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15_17, "EMAGEON_JPEG2K_INFO_00_15_17");
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15_18, "EMAGEON_JPEG2K_INFO_00_15_18");
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15_19, "EMAGEON_JPEG2K_INFO_00_15_19");
//
//        src_dobj.putString( EMAGEON_JPEG2K_INFO_01, "EMAGEON_JPEG2K_INFO_01");
//
//        src_dobj.putString( orphan0, "orphan0");
//        src_dobj.putString( orphan2, "orphan2");
//
//        src_dobj.putString( SPI_RELEASE_1_ID11, "SPI_RELEASE_1_ID11");
//        src_dobj.putString( SPI_RELEASE_1_ID11_10, "SPI_RELEASE_1_ID11_10");
//
//        src_dobj.putString( SIEMENS_MEDCOM_HEADER_ID29, "SIEMENS_MEDCOM_HEADER_ID29");
//        src_dobj.putString( SIEMENS_MEDCOM_OOG_ID29, "SIEMENS_MEDCOM_OOG_ID29");
//
//        src_dobj.putString( SIEMENS_MEDCOM_HEADER_ID29_31, "SIEMENS_MEDCOM_HEADER_ID29_31");
//        src_dobj.putString( SIEMENS_MEDCOM_HEADER_ID29_34, "SIEMENS_MEDCOM_HEADER_ID29_34");
//        src_dobj.putString( SIEMENS_MEDCOM_OOG_ID29_08, "SIEMENS_MEDCOM_OOG_ID29_08");
//        src_dobj.putString( SIEMENS_MEDCOM_OOG_ID29_09, "SIEMENS_MEDCOM_OOG_ID29_09");
//        src_dobj.putString( SIEMENS_MEDCOM_OOG_ID29_10, "SIEMENS_MEDCOM_OOG_ID29_10");
//
//        src_dobj.putString( SIENET_ID91, "SIENET_ID91");
//        src_dobj.putString( SIENET_ID91_20, "SIENET_ID91_20");
//
//        src_dobj.putString( SIENET_ID95, "SIENET_ID95");
//        src_dobj.putString( SIENET_ID95_10, "SIENET_ID95_10");
//
//        src_dobj.putString( SIENET_ID97, "SIENET_ID97");
//        src_dobj.putString( SIENET_ID97_03, "SIEMENS_MEDCOM_OOG_ID29");
//
//        src_dobj.putString( SIENET_ID99, "SIENET_ID99");
//        src_dobj.putString( SIENET_ID99_02, "SIENET_ID99_02");
//        src_dobj.putString( SIENET_ID99_05, "SIENET_ID99_05");

        src_dobj.putString( ELSCINT1_E1_ID, "ELSCINT1");
        src_dobj.putString( ELSCINT1_E1_01, "ELSCINT1_31_01");

        return src_dobj;
    }

    private static int[] MODALITY               = {0x00080060};

    private static int[] PATIENT_NAME      = {0x00100010};

    private static int[] SEQ1_1      = {0x00080066,0,0x00100010};
    private static int[] SEQ1_2      = {0x00080066,0,0x00100011};
    private static int[] SEQ1_SEQ1_1      = {0x00080066,0,0x00100020,0,0x00100010};
    private static int[] SEQ1_SEQ1_2      = {0x00080066,0,0x00100020,0,0x00100011};


    private static int[] SPI_RELEASE_1_ID9      = {0x00090010};
    private static int[] EMAGEON_STUDY_HOME_ID  = {0x00090011};
    private static int[] EMAGEON_JPEG2K_INFO_ID = {0x00090012};

    private static int[] SPI_RELEASE_1_15      = {0x00091015};
    private static int[] EMAGEON_STUDY_HOME_00 = {0x00091100};
    private static int[] EMAGEON_STUDY_HOME_01 = {0x00091101};

    private static int[] EMAGEON_JPEG2K_INFO_00 = {0x00091200};

    private static int[] EMAGEON_JPEG2K_INFO_00_13    = {0x00091200,0,0x00232013};
    private static int[] EMAGEON_JPEG2K_INFO_00_15    = {0x00091200,0,0x00232015};
    private static int[] EMAGEON_JPEG2K_INFO_00_15_16 = {0x00091200,0,0x00232015,0,0x00232016};
    private static int[] EMAGEON_JPEG2K_INFO_00_15_17 = {0x00091200,0,0x00232015,0,0x00232017};
    private static int[] EMAGEON_JPEG2K_INFO_00_15_18 = {0x00091200,0,0x00232015,0,0x00232018};
    private static int[] EMAGEON_JPEG2K_INFO_00_15_19 = {0x00091200,0,0x00232015,0,0x00232019};

    private static int[] EMAGEON_JPEG2K_INFO_01 = {0x00091201};

    private static int[] orphan0 = {0x00097700};
    private static int[] orphan2 = {0x00097702};

    private static int[] SPI_RELEASE_1_ID11    = {0x00110010};
    private static int[] SPI_RELEASE_1_ID11_10 = {0x00111010};

    private static int[] SIEMENS_MEDCOM_HEADER_ID29 = {0x00290010};
    private static int[] SIEMENS_MEDCOM_OOG_ID29    = {0x00290011};

    private static int[] SIEMENS_MEDCOM_HEADER_ID29_31 = {0x00291031};
    private static int[] SIEMENS_MEDCOM_HEADER_ID29_34 = {0x00291034};
    private static int[] SIEMENS_MEDCOM_OOG_ID29_08    = {0x00291108};
    private static int[] SIEMENS_MEDCOM_OOG_ID29_09    = {0x00291109};
    private static int[] SIEMENS_MEDCOM_OOG_ID29_10    = {0x00291110};

    private static int[] SIENET_ID91    = {0x00910010};
    private static int[] SIENET_ID91_20 = {0x00911020};

    private static int[] SIENET_ID95    = {0x00950010};
    private static int[] SIENET_ID95_10 = {0x00951010};

    private static int[] SIENET_ID97    = {0x00970010};
    private static int[] SIENET_ID97_03 = {0x00971003};

    private static int[] SIENET_ID99    = {0x00990010};
    private static int[] SIENET_ID99_02 = {0x00991002};
    private static int[] SIENET_ID99_05 = {0x00991005};

    private static int[] ELSCINT1_E1_ID = {0x00E10010};
    private static int[] ELSCINT1_E1_01 = {0x00E11001};
}
