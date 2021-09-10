/*
 * DicomEdit: TestFunctions
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.junit.Ignore;
import org.junit.Test;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.test.workers.resources.ResourceManager;

import java.io.ByteArrayInputStream;
import java.io.File;

import static org.junit.Assert.*;

/**
 * Run test deleting invalid private tags.
 *
 */
public class TestMixedPrivateStandardSequence {

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }
    private static final ResourceManager _resourceManager = ResourceManager.getInstance();
    private static final File de11 = _resourceManager.getTestResourceFile("dicom/IM_0001");
    private static final File mellon = _resourceManager.getTestResourceFile("dicom/mellon.dcm");

    @Test
    @Ignore
    public void test() {
        try {
//            DicomObjectI dobj = DicomObjectFactory.newInstance(de11);
            DicomObjectI dobj = DicomObjectFactory.newInstance(mellon);

            TestUtils.TestTag    p1 = new TestUtils.TestTag( 0x20010010, "Philips Imaging DD 001");
            TestUtils.TestSeqTag p2 = new TestUtils.TestSeqTag(new int[]{0x2001105f, 0, 0x20010010},  "Philips Imaging DD 001");
            TestUtils.TestSeqTag p3 = new TestUtils.TestSeqTag(new int[]{0x2001105f, 0, 0x20011032},  "0.0");
            TestUtils.TestSeqTag p4 = new TestUtils.TestSeqTag(new int[]{0x2001105f, 0, 0x20050014},  "Philips MR Imaging DD 005");
            TestUtils.TestSeqTag p5 = new TestUtils.TestSeqTag(new int[]{0x2001105f, 0, 0x2005143e},  "1.7E38");
            TestUtils.TestSeqTag s0 = new TestUtils.TestSeqTag(new int[]{0x52009230, 0, 0x20050014},  "Philips MR Imaging DD 005");
            TestUtils.TestSeqTag s0_1 = new TestUtils.TestSeqTag(new int[]{0x52009230, 0, 0x2005140f},  "");
            TestUtils.TestSeqTag s0_2 = new TestUtils.TestSeqTag(new int[]{0x52009230, 0, 0x2005140f, 0, 0x00080008},  "ORIGINAL\\PRIMARY\\M_SE\\M\\SE");
            TestUtils.TestSeqTag s1 = new TestUtils.TestSeqTag(new int[]{0x52009230, 1, 0x20050014},  "Philips MR Imaging DD 005");
            TestUtils.TestSeqTag s1_1 = new TestUtils.TestSeqTag(new int[]{0x52009230, 1, 0x2005140f},  "");
            TestUtils.TestSeqTag s1_2 = new TestUtils.TestSeqTag(new int[]{0x52009230, 1, 0x2005140f, 0, 0x00080008},  "ORIGINAL\\PRIMARY\\M_SE\\M\\SE");
            TestUtils.TestSeqTag s2 = new TestUtils.TestSeqTag(new int[]{0x52009230, 2, 0x20050014},  "Philips MR Imaging DD 005");
            TestUtils.TestSeqTag s2_1 = new TestUtils.TestSeqTag(new int[]{0x52009230, 2, 0x2005140f},  "");
            TestUtils.TestSeqTag s2_2 = new TestUtils.TestSeqTag(new int[]{0x52009230, 2, 0x2005140f, 0, 0x00080008},  "ORIGINAL\\PRIMARY\\M_SE\\M\\SE");

            assertEquals( p1.value, dobj.getString( p1.tag));
            assertEquals( p2.value, dobj.getString( p2.tag));
            assertEquals( p3.value, dobj.getString( p3.tag));
            assertEquals( p4.value, dobj.getString( p4.tag));
            assertEquals( p5.value, dobj.getString( p5.tag));
            assertEquals( s0.value, dobj.getString( s0.tag));
            assertTrue( dobj.contains( s0_1.tag));
            assertEquals( s0_2.value, dobj.getString( s0_2.tag));
            assertEquals( s1.value, dobj.getString( s1.tag));
            assertTrue( dobj.contains( s1_1.tag));
            assertEquals( s1_2.value, dobj.getString( s0_2.tag));
            assertEquals( s2.value, dobj.getString( s2.tag));
            assertTrue( dobj.contains( s2_1.tag));
            assertEquals( s2_2.value, dobj.getString( s0_2.tag));

            String script = "-(2001,{Philips Imaging DD 001}5F)[%]/(2001,{Philips Imaging DD 001}32)\n" +
                    "-(2001,{Philips Imaging DD 001}5F)[%]/(2005,{Philips MR Imaging DD 005}3e)\n" +
                    "-(5200,9230)[1]/(2005,{Philips MR Imaging DD 005}XX)\n";

            final BaseScriptApplicator sa = new BaseScriptApplicator( bytes( script));
            dobj = sa.apply( dobj);

            assertEquals( p1.value, dobj.getString( p1.tag));
            assertEquals( p2.value, dobj.getString( p2.tag));
            assertFalse( dobj.contains( p3.tag));
            assertEquals( p4.value, dobj.getString( p4.tag));
            assertFalse( dobj.contains( p5.tag));
            assertEquals( s0.value, dobj.getString( s0.tag));
            assertTrue( dobj.contains( s0_1.tag));
            assertTrue( dobj.contains( s0_2.tag));
            assertEquals( s1.value, dobj.getString( s1.tag));
            assertTrue( dobj.contains( s1_1.tag));
            assertFalse( dobj.contains( s1_2.tag));
            assertEquals( s2.value, dobj.getString( s2.tag));
            assertTrue( dobj.contains( s2_1.tag));
            assertTrue( dobj.contains( s2_2.tag));

        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    @Ignore
    public void test2() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();

            TestUtils.TestSeqTag s0 = new TestUtils.TestSeqTag(new int[]{0x52009230, 0, 0x20050014},  "Philips MR Imaging DD 005");
            TestUtils.TestSeqTag s0_2 = new TestUtils.TestSeqTag(new int[]{0x52009230, 0, 0x2005140f, 0, 0x00080008},  "ORIGINAL\\PRIMARY\\M_SE\\M\\SE");
            TestUtils.TestSeqTag s1 = new TestUtils.TestSeqTag(new int[]{0x52009230, 1, 0x20050014},  "Philips MR Imaging DD 005");
            TestUtils.TestSeqTag s1_2 = new TestUtils.TestSeqTag(new int[]{0x52009230, 1, 0x2005140f, 0, 0x00080008},  "ORIGINAL\\PRIMARY\\M_SE\\M\\SE");
            TestUtils.TestSeqTag s2 = new TestUtils.TestSeqTag(new int[]{0x52009230, 2, 0x20050014},  "Philips MR Imaging DD 005");
            TestUtils.TestSeqTag s2_2 = new TestUtils.TestSeqTag(new int[]{0x52009230, 2, 0x2005140f, 0, 0x00080008},  "ORIGINAL\\PRIMARY\\M_SE\\M\\SE");

            dobj.putString( s0.tag, s0.value);
            dobj.putString( s0_2.tag, s0_2.value);
            dobj.putString( s1.tag, s1.value);
            dobj.putString( s1_2.tag, s1_2.value);
            dobj.putString( s2.tag, s2.value);
            dobj.putString( s2_2.tag, s2_2.value);

            assertEquals( s0.value, dobj.getString( s0.tag));
            assertEquals( s0_2.value, dobj.getString( s0_2.tag));
            assertEquals( s1.value, dobj.getString( s1.tag));
            assertEquals( s1_2.value, dobj.getString( s0_2.tag));
            assertEquals( s2.value, dobj.getString( s2.tag));
            assertEquals( s2_2.value, dobj.getString( s2_2.tag));

            String script = "-(2001,{Philips Imaging DD 001}5F)[%]/(2001,{Philips Imaging DD 001}32)\n" +
                    "-(2001,{Philips Imaging DD 001}5F)[%]/(2005,{Philips MR Imaging DD 005}3e)\n" +
                    "-(5200,9230)[1]/(2005,{Philips MR Imaging DD 005}XX)\n";

            final BaseScriptApplicator sa = new BaseScriptApplicator( bytes( script));
            dobj = sa.apply( dobj);

            assertEquals( s0.value, dobj.getString( s0.tag));
            assertTrue( dobj.contains( s0_2.tag));
            assertFalse( dobj.contains( s1.tag));
            assertFalse( dobj.contains( s1_2.tag));
            assertEquals( s2.value, dobj.getString( s2.tag));
            assertTrue( dobj.contains( s2_2.tag));

        }
        catch( Exception e) {
            fail("Unexpected exception: " + e);
        }
    }


    /**
     * <pre>
     * (0029,0010) LO #26 [REASONABLE PERSON HEADER1] PrivateCreatorID      retain
     * (0029,0011) LO #26 [REASONABLE PERSON HEADER2] PrivateCreatorID      retain
     * (0029,0012) LO #14 [NAUGHTY PERSON] PrivateCreatorID                 delete
     * (0029,00E1) LO #14 [NAUGHTY PERSON] PrivateCreatorID                 delete
     * (0029,1008) ST #4 [MLO]                                              retain
     * (0029,1009) CS #4 [YES]                                              retain
     * (0029,11AA) LT #4 [meow]                                             retain
     * (0029,1231) ST #4 [uhhh]                                             delete
     * (0029,E131) ST #4 [uhhh]                                             delete
     * (0049,0010) LO #26 [REASONABLE PERSON HEADER1] PrivateCreatorID      retain
     * (0049,0011) LO #26 [REASONABLE PERSON HEADER2] PrivateCreatorID      retain
     * (0049,0012) LO #14 [NAUGHTY PERSON] PrivateCreatorID                 delete
     * (0049,00E1) LO #14 [NAUGHTY PERSON] PrivateCreatorID                 delete
     * (0049,1008) ST #4 [MLO]                                              retain
     * (0049,1009) CS #4 [YES]                                              retain
     * (0049,11AA) LT #4 [meow]                                             retain
     * (0049,1231) ST #4 [uhhh]                                             delete
     * (0049,E131) ST #4 [uhhh]                                             delete
     * </pre>
     */
    @Test
    public void testSimple() throws MizerException {

//        final DicomObject privateSeqItem = new DicomObject();
//        privateSeqItem.putNonexistenceChecks("(2001,1032)", "(2005,133e)");
//        privateSeqItem.putValueEqualCheck("(2001,1033)", "AP");
//        privateSeqItem.putValueEqualCheck("(2005,1390)", "R_A");
//        root.putSequenceCheck("(2001,105F)", new DicomSequence(privateSeqItem));
//
//        final DicomObject perFrameFunctionalGroupsSeqItem0 = new DicomObject();
//        final DicomObject innerSeqItem0 = new DicomObject();
//        innerSeqItem0.putValueEqualCheck("(0018,0021)", "SK");
//        perFrameFunctionalGroupsSeqItem0.putSequenceCheck("(2005,140f)", new DicomSequence(innerSeqItem0));
//        final DicomObject perFrameFunctionalGroupsSeqItem1 = new DicomObject();
//        perFrameFunctionalGroupsSeqItem1.putWildcardedNonexistenceCheck("(2005,14XX)");
//        final DicomObject perFrameFunctionalGroupsSeqItem2 = new DicomObject();
//        final DicomObject innerSeqItem1 = new DicomObject();
//        innerSeqItem1.putValueEqualCheck("(0018,0020)", "SE");
//        perFrameFunctionalGroupsSeqItem2.putSequenceCheck("(2005,140f)", new DicomSequence(innerSeqItem1));
//        root.putSequenceCheck("(5200,9230)", new DicomSequence(perFrameFunctionalGroupsSeqItem0, perFrameFunctionalGroupsSeqItem1, perFrameFunctionalGroupsSeqItem2));
//
//        TestUtils.TestSeqTag s1_0_2 = new TestUtils.TestSeqTag( new int[] {0x2001105F, 0, 0x20011032}, "s1 item0 2");
//        TestUtils.TestSeqTag s1_0_2 = new TestUtils.TestSeqTag( new int[] {0x2001105F, 0, 0x2005133e}, "s1 item0 2");
//        TestUtils.TestSeqTag s1_0_2 = new TestUtils.TestSeqTag( new int[] {0x2001105F, 0, 0x20011033}, "AP");
//        TestUtils.TestSeqTag s1_0_2 = new TestUtils.TestSeqTag( new int[] {0x2001105F, 0, 0x20051390}, "R_A");
//
//        TestUtils.TestSeqTag s1_0_2 = new TestUtils.TestSeqTag( new int[] {0x52009230, 0, 0x2005140f, 0, 0x00180021}, "SK");
//        TestUtils.TestSeqTag s1_0_2 = new TestUtils.TestSeqTag( new int[] {0x52009230, 1, 0x2005140f, 0, 0x00180021}, "SK");
//        TestUtils.TestSeqTag s1_0_2 = new TestUtils.TestSeqTag( new int[] {0x52009230, 2, 0x2005140f, 0, 0x00180021}, "SK");

        TestUtils.TestTag p1   = new TestUtils.TestTag(0x00290010, "REASONABLE PERSON HEADER1");
        TestUtils.TestTag p2   = new TestUtils.TestTag(0x00290011, "REASONABLE PERSON HEADER2");
        TestUtils.TestTag p3   = new TestUtils.TestTag(0x00290012, "NAUGHTY PERSON");
        TestUtils.TestTag p4   = new TestUtils.TestTag(0x002900E1, "NAUGHTY PERSON");
        TestUtils.TestTag p1_1 = new TestUtils.TestTag(0x00291008, "MLO");
        TestUtils.TestTag p1_2 = new TestUtils.TestTag(0x00291009, "YES");
        TestUtils.TestTag p2_1 = new TestUtils.TestTag(0x002911AA, "meow");
        TestUtils.TestTag p3_1 = new TestUtils.TestTag(0x00291231, "uhhh");
        TestUtils.TestTag p4_1 = new TestUtils.TestTag(0x0029E131, "uhhh");
        TestUtils.TestTag q1   = new TestUtils.TestTag(0x00490010, "REASONABLE PERSON HEADER1");
        TestUtils.TestTag q2   = new TestUtils.TestTag(0x00490011, "REASONABLE PERSON HEADER2");
        TestUtils.TestTag q3   = new TestUtils.TestTag(0x00490012, "NAUGHTY PERSON");
        TestUtils.TestTag q4   = new TestUtils.TestTag(0x004900E1, "NAUGHTY PERSON");
        TestUtils.TestTag q1_1 = new TestUtils.TestTag(0x00491008, "MLO");
        TestUtils.TestTag q1_2 = new TestUtils.TestTag(0x00491009, "YES");
        TestUtils.TestTag q2_1 = new TestUtils.TestTag(0x004911AA, "meow");
        TestUtils.TestTag q3_1 = new TestUtils.TestTag(0x00491231, "uhhh");
        TestUtils.TestTag q4_1 = new TestUtils.TestTag(0x0049E131, "uhhh");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( p1.tag, p1.value);
        dobj.putString( p2.tag, p2.value);
        dobj.putString( p3.tag, p3.value);
        dobj.putString( p4.tag, p4.value);
        dobj.putString( p1_1.tag, p1_1.value);
        dobj.putString( p1_2.tag, p1_2.value);
        dobj.putString( p2_1.tag, p2_1.value);
        dobj.putString( p3_1.tag, p3_1.value);
        dobj.putString( p4_1.tag, p4_1.value);
        dobj.putString( q1.tag, q1.value);
        dobj.putString( q2.tag, q2.value);
        dobj.putString( q3.tag, q3.value);
        dobj.putString( q4.tag, q4.value);
        dobj.putString( q1_1.tag, q1_1.value);
        dobj.putString( q1_2.tag, q1_2.value);
        dobj.putString( q2_1.tag, q2_1.value);
        dobj.putString( q3_1.tag, q3_1.value);
        dobj.putString( q4_1.tag, q4_1.value);

        assertTrue( dobj.contains( p1.tag));
        assertTrue( dobj.contains( p2.tag));
        assertTrue( dobj.contains( p3.tag));
        assertTrue( dobj.contains( p4.tag));
        assertTrue( dobj.contains( p1_1.tag));
        assertTrue( dobj.contains( p1_2.tag));
        assertTrue( dobj.contains( p2_1.tag));
        assertTrue( dobj.contains( p3_1.tag));
        assertTrue( dobj.contains( p4_1.tag));
        assertTrue( dobj.contains( q1.tag));
        assertTrue( dobj.contains( q2.tag));
        assertTrue( dobj.contains( q3.tag));
        assertTrue( dobj.contains( q4.tag));
        assertTrue( dobj.contains( q1_1.tag));
        assertTrue( dobj.contains( q1_2.tag));
        assertTrue( dobj.contains( q2_1.tag));
        assertTrue( dobj.contains( q3_1.tag));
        assertTrue( dobj.contains( q4_1.tag));

        String script = "-(0029,{NAUGHTY PERSON}XX)\n" +
                "-(0049,{NAUGHTY PERSON}31)";
        final BaseScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply( dobj);

        assertTrue( dobj.contains( p1.tag));
        assertTrue( dobj.contains( p2.tag));
        assertFalse( dobj.contains( p3.tag));
        assertFalse( dobj.contains( p4.tag));
        assertTrue( dobj.contains( p1_1.tag));
        assertTrue( dobj.contains( p1_2.tag));
        assertTrue( dobj.contains( p2_1.tag));
        assertFalse( dobj.contains( p3_1.tag));
        assertFalse( dobj.contains( p4_1.tag));
        assertTrue( dobj.contains( q1.tag));
        assertTrue( dobj.contains( q2.tag));
        assertFalse( dobj.contains( q3.tag));
        assertFalse( dobj.contains( q4.tag));
        assertTrue( dobj.contains( q1_1.tag));
        assertTrue( dobj.contains( q1_2.tag));
        assertTrue( dobj.contains( q2_1.tag));
        assertFalse( dobj.contains( q3_1.tag));
        assertFalse( dobj.contains( q4_1.tag));
    }

}
