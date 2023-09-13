/*
 * DicomEdit: TestFunctions
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationRuntimeException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.test.workers.resources.ResourceManager;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;

import static org.junit.Assert.*;

/**
 * Run tests of retainPrivateTags function.
 *
 */
public class TestRetainPrivateTagsFunction {

    private static final ResourceManager _resourceManager = ResourceManager.getInstance();
    private static final File de11 = _resourceManager.getTestResourceFile("dicom/IM_0001");
    private static final File FILE4 = _resourceManager.getTestResourceFile("dicom/1.2.840.113717.2.21733635.1-3-2-7b04bw.dcm");

    /**
     * <pre>
     * (0009,0012) LO #2 [p1] Private Creator Data Element    delete
     * (0009,1200) LO #4 [p1_0] ?                             delete
     * (0009,1201) LO #4 [p1_1] ?                             delete
     * (0029,0011) LO #4 [sm1] Private Creator Data Element   retain
     * (0029,1111) LO #6 [sm1_0] ?                            retain
     * (0029,11F1) LO #6 [sm1_1] ?                            retain
     * </pre>
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testSimpleString() throws MizerException {
        TestUtils.TestTag p1 = new TestUtils.TestTag(0x00090012, "p1");
        TestUtils.TestTag p1_0 = new TestUtils.TestTag(0x00091200, "p1_0");
        TestUtils.TestTag p1_1 = new TestUtils.TestTag(0x00091201, "p1_1");
        TestUtils.TestTag sm1 = new TestUtils.TestTag(0x00290011, "sm1");
        TestUtils.TestTag sm1_0 = new TestUtils.TestTag(0x00291111, "sm1_0");
        TestUtils.TestTag sm1_1 = new TestUtils.TestTag(0x002911F1, "sm1_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( p1.tag, p1.initialValue);
        dobj.putString( p1_0.tag, p1_0.initialValue);
        dobj.putString( p1_1.tag, p1_1.initialValue);
        dobj.putString( sm1.tag, sm1.initialValue);
        dobj.putString( sm1_0.tag, sm1_0.initialValue);
        dobj.putString( sm1_1.tag, sm1_1.initialValue);

        assertTrue( dobj.contains( p1.tag));
        assertTrue( dobj.contains( p1_0.tag));
        assertTrue( dobj.contains( p1_1.tag));
        assertTrue( dobj.contains( sm1.tag));
        assertTrue( dobj.contains( sm1_0.tag));
        assertTrue( dobj.contains( sm1_1.tag));

        String script = "retainPrivateTags[ \"(0029,{sm1}XX)\"]";
        final BaseScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply( dobj);

        assertFalse( dobj.contains( p1.tag));
        assertFalse( dobj.contains( p1_0.tag));
        assertFalse( dobj.contains( p1_1.tag));
        assertTrue( dobj.contains( sm1.tag));
        assertTrue( dobj.contains( sm1_0.tag));
        assertTrue( dobj.contains( sm1_1.tag));
    }

    /**
     * <pre>
     * (0009,0012) LO #2 [p1] Private Creator Data Element    delete
     * (0009,1200) LO #4 [p1_0] ?                             delete
     * (0009,1201) LO #4 [p1_1] ?                             delete
     * (0029,0011) LO #4 [sm1] Private Creator Data Element   retain
     * (0029,1111) LO #6 [sm1_0] ?                            retain
     * (0029,11F1) LO #6 [sm1_1] ?                            retain
     * </pre>
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testSimpleTagPath() throws MizerException {
        TestUtils.TestTag p1 = new TestUtils.TestTag(0x00090012, "p1");
        TestUtils.TestTag p1_0 = new TestUtils.TestTag(0x00091200, "p1_0");
        TestUtils.TestTag p1_1 = new TestUtils.TestTag(0x00091201, "p1_1");
        TestUtils.TestTag sm1 = new TestUtils.TestTag(0x00290011, "sm1");
        TestUtils.TestTag sm1_0 = new TestUtils.TestTag(0x00291111, "sm1_0");
        TestUtils.TestTag sm1_1 = new TestUtils.TestTag(0x002911F1, "sm1_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( p1.tag, p1.initialValue);
        dobj.putString( p1_0.tag, p1_0.initialValue);
        dobj.putString( p1_1.tag, p1_1.initialValue);
        dobj.putString( sm1.tag, sm1.initialValue);
        dobj.putString( sm1_0.tag, sm1_0.initialValue);
        dobj.putString( sm1_1.tag, sm1_1.initialValue);

        assertTrue( dobj.contains( p1.tag));
        assertTrue( dobj.contains( p1_0.tag));
        assertTrue( dobj.contains( p1_1.tag));
        assertTrue( dobj.contains( sm1.tag));
        assertTrue( dobj.contains( sm1_0.tag));
        assertTrue( dobj.contains( sm1_1.tag));

        String script = "retainPrivateTags[ (0029,{sm1}XX)]";
        final BaseScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply( dobj);

        assertFalse( dobj.contains( p1.tag));
        assertFalse( dobj.contains( p1_0.tag));
        assertFalse( dobj.contains( p1_1.tag));
        assertTrue( dobj.contains( sm1.tag));
        assertTrue( dobj.contains( sm1_0.tag));
        assertTrue( dobj.contains( sm1_1.tag));
    }

    @Test(expected = ScriptEvaluationRuntimeException.class)
    public void doesNotSkipNonTagPathArguments() throws MizerException {
        TestUtils.TestTag p1 = new TestUtils.TestTag(0x00090012, "p1");
        TestUtils.TestTag p1_0 = new TestUtils.TestTag(0x00091200, "p1_0");
        TestUtils.TestTag p1_1 = new TestUtils.TestTag(0x00091201, "p1_1");
        TestUtils.TestTag sm1 = new TestUtils.TestTag(0x00290011, "sm1");
        TestUtils.TestTag sm1_0 = new TestUtils.TestTag(0x00291111, "sm1_0");
        TestUtils.TestTag sm1_1 = new TestUtils.TestTag(0x002911F1, "sm1_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( p1.tag, p1.initialValue);
        dobj.putString( p1_0.tag, p1_0.initialValue);
        dobj.putString( p1_1.tag, p1_1.initialValue);
        dobj.putString( sm1.tag, sm1.initialValue);
        dobj.putString( sm1_0.tag, sm1_0.initialValue);
        dobj.putString( sm1_1.tag, sm1_1.initialValue);

        assertTrue( dobj.contains( p1.tag));
        assertTrue( dobj.contains( p1_0.tag));
        assertTrue( dobj.contains( p1_1.tag));
        assertTrue( dobj.contains( sm1.tag));
        assertTrue( dobj.contains( sm1_0.tag));
        assertTrue( dobj.contains( sm1_1.tag));

        String script = "retainPrivateTags[ (0029,{sm1}XX), \"fubar\", 1]";
        final BaseScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply( dobj);
    }

    /**
     * <pre>
     * (0010,0010) LO #2 [t1] Patient’s Name                    retain
     * (0042,0010) SQ #-1 [2 items] Document Title              retain
     *   >ITEM #1:
     *   >(0010,0010) LO #8 [t2_0_t1] Patient’s Name            retain
     *   >(0011,0010) LO #4 [pb1] Private Creator Data Element  delete
     *   >(0011,1033) LO #6 [pb1_1] ?                           delete
     *   >ITEM #2:
     *   >(0010,0010) LO #8 [t2_1_t1] Patient’s Name            retain
     *   >(0011,0010) LO #4 [pb2] Private Creator Data Element  delete
     *   >(0011,1033) LO #6 [pb2_1] ?                           delete
     * </pre>
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testPvtTagsInPublicSeq() throws MizerException {
        // retain private tags that aren't in the object so all pvt tags should be removed.
        String script = "retainPrivateTags[ (0029,{TEST}XX)]";

        TestUtils.TestTag t1 = new TestUtils.TestTag(0x00100010, "t1");
        TestUtils.TestTag t2 = new TestUtils.TestTag(0x00420010, "t2");
        TestUtils.TestSeqTag t2_0_t1 = new TestUtils.TestSeqTag(new int[]{0x00420010,0,0x00100010}, "t2_0_t1");
        TestUtils.TestSeqTag pb1 = new TestUtils.TestSeqTag(new int[]{0x00420010,0,0x00110010}, "pb1");
        TestUtils.TestSeqTag pb1_1 = new TestUtils.TestSeqTag(new int[]{0x00420010,0,0x00111033}, "pb1_1");
        TestUtils.TestSeqTag t2_1_t1 = new TestUtils.TestSeqTag(new int[]{0x00420010,1,0x00100010}, "t2_1_t1");
        TestUtils.TestSeqTag pb2 = new TestUtils.TestSeqTag(new int[]{0x00420010,1,0x00110010}, "pb2");
        TestUtils.TestSeqTag pb2_1 = new TestUtils.TestSeqTag(new int[]{0x00420010,1,0x00111033}, "pb2_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();
        dobj.putString( t1.tag, t1.initialValue);
        dobj.putString( t2.tag, t2.initialValue);
        dobj.putString( t2_0_t1.tag, t2_0_t1.initialValue);
        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);
        dobj.putString( t2_1_t1.tag, t2_1_t1.initialValue);
        dobj.putString( pb2.tag, pb2.initialValue);
        dobj.putString( pb2_1.tag, pb2_1.initialValue);

        assertTrue( dobj.contains( t1.tag));
        assertTrue( dobj.contains( t2.tag));
        assertTrue( dobj.contains( t2_0_t1.tag));
        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( t2_1_t1.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertTrue( dobj.contains( t1.tag));
        assertTrue( dobj.contains( t2.tag));
        assertTrue( dobj.contains( t2_0_t1.tag));
        assertFalse( dobj.contains( pb1.tag));
        assertFalse( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( t2_1_t1.tag));
        assertFalse( dobj.contains( pb2.tag));
        assertFalse( dobj.contains( pb2_1.tag));
    }

    /**
     * <pre>
     * (0009,0012) LO #4 [pb1] Private Creator Data Element       delete
     * (0009,1200) SQ #-1 [1 item] ?                              delete
     *   >ITEM #1:
     *   >(0023,0020) LO #4 [pb2] Private Creator Data Element    delete
     *   >(0023,2015) SQ #-1 [1 item] ?                           delete
     *     >>ITEM #1:
     *     >>(0023,0020) LO #4 [pb3] Private Creator Data Element delete
     * </pre>
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testEmptyPvtSeqs() throws MizerException {
        String script = "retainPrivateTags[ (0029,{TEST}XX)]";
        TestUtils.TestTag pb1 = new TestUtils.TestTag(0x00090012, "pb1");
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x00091200, "pb1_1");
        TestUtils.TestSeqTag pb2 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00230020}, "pb2");
        TestUtils.TestSeqTag pb2_1 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00232015}, "pb2_1");
        TestUtils.TestSeqTag pb3 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00230020}, "pb3");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);
        dobj.putString( pb2.tag, pb2.initialValue);
        dobj.putString( pb2_1.tag, pb2_1.initialValue);
        dobj.putString( pb3.tag, pb3.initialValue);

        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb3.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertFalse( dobj.contains( pb1.tag));
        assertFalse( dobj.contains( pb1_1.tag));
        assertFalse( dobj.contains( pb2.tag));
        assertFalse( dobj.contains( pb2_1.tag));
        assertFalse( dobj.contains( pb3.tag));
    }

    /**
     * <pre>
     * (0010,0010) LO #2 [t1] Patient’s Name                         retain
     * (0019,0012) LO #4 [pb1] Private Creator Data Element          delete
     * (0019,1201) LO #6 [pb1_1] ?                                   delete
     * (0019,1202) SQ #-1 [1 item] ?                                 delete
     *   >ITEM #1:
     *   >(0023,0020) LO #4 [pb2] Private Creator Data Element       delete
     *   >(0023,2001) LO #6 [pb2_1] ?                                delete
     *   >(0023,2015) SQ #-1 [1 item] ?                              delete
     *     >>ITEM #1:
     *     >>(0023,0020) LO #4 [pb3] Private Creator Data Element    delete
     *     >>(0023,20FF) LO #6 [pb3_1] ?                             delete
     * (0040,1200) SQ #-1 [1 item] ?                                 retain
     *   >ITEM #1:
     *   >(0018,0021) LO #4 [t2_1] Sequence Variant                  retain
     *   >(0018,0022) LO #4 [t2_2] Scan Options                      retain
     *   >(0029,0014) LO #4 [pb4] Private Creator Data Element       delete
     *   >(0029,1400) SQ #-1 [1 item] ?                              delete
     *     >>ITEM #1:
     *     >>(0018,0010) LO #8 [pb4_1_t1] Contrast/Bolus Agent       delete
     * </pre>
     *
    * @throws MizerException unexpected exception
     */
    @Test
    public void testMixedSeqs() throws MizerException {
        String script = "retainPrivateTags[ (0029,{TEST}XX)]";
        TestUtils.TestTag t1 = new TestUtils.TestTag(0x00100010, "t1");
        TestUtils.TestTag pb1 = new TestUtils.TestTag(0x00190012, "pb1");
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x00191201, "pb1_1");
        TestUtils.TestTag pb1_2 = new TestUtils.TestTag(0x00191202, "pb1_2");
        TestUtils.TestSeqTag pb2 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00230020}, "pb2");
        TestUtils.TestSeqTag pb2_1 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00232001}, "pb2_1");
        TestUtils.TestSeqTag pb2_2 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00232015}, "pb2_2");
        TestUtils.TestSeqTag pb3 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00232015,0,0x00230020}, "pb3");
        TestUtils.TestSeqTag pb3_1 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00232015,0,0x002320FF}, "pb3_1");
        TestUtils.TestTag t2 = new TestUtils.TestTag(0x00401200, "t2");
        TestUtils.TestSeqTag t2_1 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00180021}, "t2_1");
        TestUtils.TestSeqTag t2_2 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00180022}, "t2_2");
        TestUtils.TestSeqTag pb4 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00290014}, "pb4");
        TestUtils.TestSeqTag pb4_1 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00291400}, "pb4_1");
        TestUtils.TestSeqTag pb4_1_t1 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00291400,0,0x00180010}, "pb4_1_t1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( t1.tag, t1.initialValue);
        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);
        dobj.putString( pb1_2.tag, pb1_2.initialValue);
        dobj.putString( pb2.tag, pb2.initialValue);
        dobj.putString( pb2_1.tag, pb2_1.initialValue);
        dobj.putString( pb2_2.tag, pb2_2.initialValue);
        dobj.putString( pb3.tag, pb3.initialValue);
        dobj.putString( pb3_1.tag, pb3_1.initialValue);
        dobj.putString( t2.tag, t2.initialValue);
        dobj.putString( t2_1.tag, t2_1.initialValue);
        dobj.putString( t2_2.tag, t2_2.initialValue);
        dobj.putString( pb4.tag, pb4.initialValue);
        dobj.putString( pb4_1.tag, pb4_1.initialValue);
        dobj.putString( pb4_1_t1.tag, pb4_1_t1.initialValue);

        assertTrue( dobj.contains( t1.tag));
        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb1_2.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb2_2.tag));
        assertTrue( dobj.contains( pb3.tag));
        assertTrue( dobj.contains( pb3_1.tag));
        assertTrue( dobj.contains( t2.tag));
        assertTrue( dobj.contains( t2_1.tag));
        assertTrue( dobj.contains( t2_2.tag));
        assertTrue( dobj.contains( pb4.tag));
        assertTrue( dobj.contains( pb4_1.tag));
        assertTrue( dobj.contains( pb4_1_t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertTrue( dobj.contains( t1.tag));
        assertFalse( dobj.contains( pb1.tag));
        assertFalse( dobj.contains( pb1_1.tag));
        assertFalse( dobj.contains( pb1_2.tag));
        assertFalse( dobj.contains( pb2.tag));
        assertFalse( dobj.contains( pb2_1.tag));
        assertFalse( dobj.contains( pb2_2.tag));
        assertFalse( dobj.contains( pb3.tag));
        assertFalse( dobj.contains( pb3_1.tag));
        assertTrue( dobj.contains( t2.tag));
        assertTrue( dobj.contains( t2_1.tag));
        assertTrue( dobj.contains( t2_2.tag));
        assertFalse( dobj.contains( pb4.tag));
        assertFalse( dobj.contains( pb4_1.tag));
        assertFalse( dobj.contains( pb4_1_t1.tag));
    }

    /**
     * <pre>
     * (0010,0010) LO #2 [t1] Patient’s Name                         retain
     * (0019,0012) LO #2 [pb1] Private Creator Data Element          retain
     * (0019,1201) LO #2 [pb1_1] ?                                   delete
     * (0019,1202) SQ #-1 [1 item] ?                                 retain
     *   >ITEM #1:
     *   >(0023,0020) LO #2 [pb2] Private Creator Data Element       retain
     *   >(0023,2001) LO #4 [pb2_1] ?                                delete
     *   >(0023,2015) SQ #-1 [1 item] ?                              retain
     *     >>ITEM #1:
     *     >>(0023,0020) LO #8 [pb3] Private Creator Data Element    retain
     *     >>(0023,20FF) LO #8 [pb3_1] ?                             retain
     * (0040,1200) SQ #-1 [1 item] ?                                 retain
     *   >ITEM #1:
     *   >(0018,0021) LO #6 [t2_1] Sequence Variant                  retain
     *   >(0018,0022) LO #6 [t2_2] Scan Options                      retain
     *   >(0029,0014) LO #6 [pb4] Private Creator Data Element       delete
     *   >(0029,1400) SQ #-1 [1 item] ?                              delete
     *     >>ITEM #1:
     *     >>(0018,0010) LO #10 [pb4_1_t1] Contrast/Bolus Agent      delete
     * </pre>
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testMixedSeqsRetain() throws MizerException {
        String script = "retainPrivateTags[ (0019,{pb1}02)/(0023,{pb2}15)[%]]";
        TestUtils.TestTag t1 = new TestUtils.TestTag(0x00100010, "t1");
        TestUtils.TestTag pb1 = new TestUtils.TestTag(0x00190012, "pb1");
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x00191201, "pb1_1");
        TestUtils.TestTag pb1_2 = new TestUtils.TestTag(0x00191202, "pb1_2");
        TestUtils.TestSeqTag pb2 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00230020}, "pb2");
        TestUtils.TestSeqTag pb2_1 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00232001}, "pb2_1");
        TestUtils.TestSeqTag pb2_2 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00232015}, "pb2_2");
        TestUtils.TestSeqTag pb3 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00232015,0,0x00230020}, "pb3");
        TestUtils.TestSeqTag pb3_1 = new TestUtils.TestSeqTag( new int[] {0x00191202,0,0x00232015,0,0x002320FF}, "pb3_1");
        TestUtils.TestTag t2 = new TestUtils.TestTag(0x00401200, "t2");
        TestUtils.TestSeqTag t2_1 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00180021}, "t2_1");
        TestUtils.TestSeqTag t2_2 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00180022}, "t2_2");
        TestUtils.TestSeqTag pb4 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00290014}, "pb4");
        TestUtils.TestSeqTag pb4_1 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00291400}, "pb4_1");
        TestUtils.TestSeqTag pb4_1_t1 = new TestUtils.TestSeqTag( new int[] {0x00401200,0,0x00291400,0,0x00180010}, "pb4_1_t1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( t1.tag, t1.initialValue);
        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);
        dobj.putString( pb1_2.tag, pb1_2.initialValue);
        dobj.putString( pb2.tag, pb2.initialValue);
        dobj.putString( pb2_1.tag, pb2_1.initialValue);
        dobj.putString( pb2_2.tag, pb2_2.initialValue);
        dobj.putString( pb3.tag, pb3.initialValue);
        dobj.putString( pb3_1.tag, pb3_1.initialValue);
        dobj.putString( t2.tag, t2.initialValue);
        dobj.putString( t2_1.tag, t2_1.initialValue);
        dobj.putString( t2_2.tag, t2_2.initialValue);
        dobj.putString( pb4.tag, pb4.initialValue);
        dobj.putString( pb4_1.tag, pb4_1.initialValue);
        dobj.putString( pb4_1_t1.tag, pb4_1_t1.initialValue);

        assertTrue( dobj.contains( t1.tag));
        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb1_2.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb2_2.tag));
        assertTrue( dobj.contains( pb3.tag));
        assertTrue( dobj.contains( pb3_1.tag));
        assertTrue( dobj.contains( t2.tag));
        assertTrue( dobj.contains( t2_1.tag));
        assertTrue( dobj.contains( t2_2.tag));
        assertTrue( dobj.contains( pb4.tag));
        assertTrue( dobj.contains( pb4_1.tag));
        assertTrue( dobj.contains( pb4_1_t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertTrue( dobj.contains( t1.tag));
        assertTrue( dobj.contains( pb1.tag));
        assertFalse( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb1_2.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertFalse( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb2_2.tag));
        assertTrue( dobj.contains( pb3.tag));
        assertTrue( dobj.contains( pb3_1.tag));
        assertTrue( dobj.contains( t2.tag));
        assertTrue( dobj.contains( t2_1.tag));
        assertTrue( dobj.contains( t2_2.tag));
        assertFalse( dobj.contains( pb4.tag));
        assertFalse( dobj.contains( pb4_1.tag));
        assertFalse( dobj.contains( pb4_1_t1.tag));
    }

    /**
     * Error to specify public tagPath.
     */
    @Test(expected = ScriptEvaluationRuntimeException.class)
    public void testPublicTag() throws MizerException {
        TestUtils.TestTag pb1 =   new TestUtils.TestTag(0x00190010, "pb1");
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x001910F0, "pb1_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);

        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));

        String script = "retainPrivateTags[ (0018,0010)]";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply(dobj);
    }

    /**
     * Error to address a private tag directly. The creator-id syntax must be used.
     */
    @Test(expected = MizerException.class)
    public void testPvtTagSyntax() throws MizerException {
        TestUtils.TestTag pb1 =   new TestUtils.TestTag(0x00190010, "pb1");
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x001910F0, "pb1_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);

        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));

        String script = "retainPrivateTags[ (0019,10F0)]";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply(dobj);
    }

    @Test
    public void testOrphanPvtTagPart1() throws MizerException {
        String script = "retainPrivateTags[ (0019,{pb1}F0)/(0023,{pb2}15)[%]]";
        TestUtils.TestTag pb1 =                new TestUtils.TestTag(0x00190012, "pb1");
        TestUtils.TestTag pb1_1 =              new TestUtils.TestTag(0x001912F0, "pb1_1");
        TestUtils.TestSeqTag pb2 =   new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00230020}, "pb2");
        TestUtils.TestSeqTag pb2_1 = new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232015}, "pb2_1");
        TestUtils.TestSeqTag pb2_2 = new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232022}, "pb2_2");
        TestUtils.TestSeqTag pb3 =   new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232015,0,0x00230020}, "pb3");
        TestUtils.TestSeqTag pb3_1 = new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232015,0,0x00232000}, "pb3_1");
        TestUtils.TestSeqTag pb4 =   new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232022,0,0x00230020}, "pb4");
        TestUtils.TestSeqTag pb4_1 = new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232022,0,0x00232000}, "pb4_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);
        dobj.putString( pb2.tag, pb2.initialValue);
        dobj.putString( pb2_1.tag, pb2_1.initialValue);
        dobj.putString( pb2_2.tag, pb2_2.initialValue);
        dobj.putString( pb3.tag, pb3.initialValue);
        dobj.putString( pb3_1.tag, pb3_1.initialValue);
        dobj.putString( pb4.tag, pb4.initialValue);
        dobj.putString( pb4_1.tag, pb4_1.initialValue);

        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb2_2.tag));
        assertTrue( dobj.contains( pb3.tag));
        assertTrue( dobj.contains( pb3_1.tag));
        assertTrue( dobj.contains( pb4.tag));
        assertTrue( dobj.contains( pb4_1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertFalse( dobj.contains( pb2_2.tag));
        assertTrue( dobj.contains( pb3.tag));
        assertTrue( dobj.contains( pb3_1.tag));
        assertFalse( dobj.contains( pb4.tag));
        assertFalse( dobj.contains( pb4_1.tag));
    }

    /**
     * This is the DicomObject and script used in testOrphanPvtTagPart1 but with missing creator IDs for
     * (0019,12F0[%]/(0023,2015)[%]/(0023,2000)
     * (0019,12F0[%]/(0023,2022)[%]/(0023,2000)
     *
     * The sequence item is retained.
     *
     * <pre>
     * (0019,0012) LO #4 [pb1] Private Creator Data Element         retain
     * (0019,12F0) SQ #-1 [1 item] ?                                retain
     *   >ITEM #1:
     *   >(0023,0020) LO #4 [pb2] Private Creator Data Element      retain
     *   >(0023,2015) SQ #-1 [1 item] ?                             retain
     *     >>ITEM #1:
     *     >>(0023,2000) LO #6 [pb3_1] ?                            retain
     *   >(0023,2022) SQ #-1 [1 item] ?                             delete
     *     >>ITEM #1:
     *     >>(0023,2000) LO #6 [pb4_1] ?                            delete
     * </pre>
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testOrphanPvtTagPart2() throws MizerException {
        String script = "retainPrivateTags[ (0019,{pb1}F0)/(0023,{pb2}15)[%]]";
        TestUtils.TestTag pb1 =                new TestUtils.TestTag(0x00190012, "pb1");
        TestUtils.TestTag pb1_1 =              new TestUtils.TestTag(0x001912F0, "pb1_1");
        TestUtils.TestSeqTag pb2 =   new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00230020}, "pb2");
        TestUtils.TestSeqTag pb2_1 = new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232015}, "pb2_1");
        TestUtils.TestSeqTag pb2_2 = new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232022}, "pb2_2");
//        TestUtils.TestSeqTag pb3 =   new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232015,0,0x00230020}, "pb3");
        TestUtils.TestSeqTag pb3_1 = new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232015,0,0x00232000}, "pb3_1");
//        TestUtils.TestSeqTag pb4 =   new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232022,0,0x00230020}, "pb4");
        TestUtils.TestSeqTag pb4_1 = new TestUtils.TestSeqTag( new int[] {0x001912F0,0,0x00232022,0,0x00232000}, "pb4_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);
        dobj.putString( pb2.tag, pb2.initialValue);
        dobj.putString( pb2_1.tag, pb2_1.initialValue);
        dobj.putString( pb2_2.tag, pb2_2.initialValue);
//        dobj.putString( pb3.tag, pb3.value);
        dobj.putString( pb3_1.tag, pb3_1.initialValue);
//        dobj.putString( pb4.tag, pb4.value);
        dobj.putString( pb4_1.tag, pb4_1.initialValue);

        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb2_2.tag));
//        assertTrue( dobj.contains( pb3.tag));
        assertTrue( dobj.contains( pb3_1.tag));
//        assertTrue( dobj.contains( pb4.tag));
        assertTrue( dobj.contains( pb4_1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertFalse( dobj.contains( pb2_2.tag));
//        assertTrue( dobj.contains( pb3.tag));
        assertTrue( dobj.contains( pb3_1.tag));
//        assertFalse( dobj.contains( pb4.tag));
        assertFalse( dobj.contains( pb4_1.tag));
    }

    /**
     * This is the DicomObject and script used in testOrphanPvtTagsInRootPart2 but with the creator IDs present
     * just to verify that the script works as expected with good data.
     *
     * <pre>
     * (0019,0010) LO #4 [pb1] Private Creator Data Element    delete
     * (0019,0011) LO #4 [pb2] Private Creator Data Element    retain
     * (0019,0012) LO #4 [pb3] Private Creator Data Element    retain
     * (0019,10F0) LO #6 [pb1_1] ?                             delete
     * (0019,1100) LO #6 [pb2_1] ?                             retain
     * (0019,1200) LO #6 [pb3_1] ?                             delete
     * (0019,1201) LO #6 [pb3_2] ?                             retain
     * (0019,1202) LO #6 [pb3_3] ?                             delete
     * </pre>
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testOrphanPvtTagsInRootPart1() throws MizerException {
        String script = "retainPrivateTags[ (0019,{pb2}00), (0019,{pb3}01)]";
        TestUtils.TestTag pb1 =   new TestUtils.TestTag(0x00190010, "pb1");
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x001910F0, "pb1_1");
        TestUtils.TestTag pb2 =   new TestUtils.TestTag(0x00190011, "pb2");
        TestUtils.TestTag pb2_1 = new TestUtils.TestTag(0x00191100, "pb2_1");
        TestUtils.TestTag pb3 =   new TestUtils.TestTag(0x00190012, "pb3");
        TestUtils.TestTag pb3_1 = new TestUtils.TestTag(0x00191200, "pb3_1");
        TestUtils.TestTag pb3_2 = new TestUtils.TestTag(0x00191201, "pb3_2");
        TestUtils.TestTag pb3_3 = new TestUtils.TestTag(0x00191202, "pb3_3");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1.tag, pb1.initialValue);
        dobj.putString( pb1_1.tag, pb1_1.initialValue);
        dobj.putString( pb2.tag, pb2.initialValue);
        dobj.putString( pb2_1.tag, pb2_1.initialValue);
        dobj.putString( pb3.tag, pb3.initialValue);
        dobj.putString( pb3_1.tag, pb3_1.initialValue);
        dobj.putString( pb3_2.tag, pb3_2.initialValue);
        dobj.putString( pb3_3.tag, pb3_3.initialValue);

        assertTrue( dobj.contains( pb1.tag));
        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb3.tag));
        assertTrue( dobj.contains( pb3_1.tag));
        assertTrue( dobj.contains( pb3_2.tag));
        assertTrue( dobj.contains( pb3_3.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertFalse( dobj.contains( pb1.tag));
        assertFalse( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb2.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb3.tag));
        assertFalse( dobj.contains( pb3_1.tag));
        assertTrue( dobj.contains( pb3_2.tag));
        assertFalse( dobj.contains( pb3_3.tag));
    }

    /**
     * This is the DicomObject and script used in testOrphanPvtTagsInRootPart1 but with the creator IDs removed.
     * just to verify that the script works as expected with good data.
     *
     * No tags are retained because they can not be associated with creator IDs specified in retainPrivateTag
     * arguments.
     *
     * <pre>
     * (0019,10F0) LO #6 [pb1_1] ?      delete
     * (0019,1100) LO #6 [pb2_1] ?      can't retain
     * (0019,1200) LO #6 [pb3_1] ?      delete
     * (0019,1201) LO #6 [pb3_2] ?      can't retain
     * (0019,1202) LO #6 [pb3_3] ?      delete
     * </pre>
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testOrphanPvtTagsInRootPart2() throws MizerException {
        String script = "retainPrivateTags[ (0019,{pb2}00), (0019,{pb3}01)]";
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x001910F0, "pb1_1");
        TestUtils.TestTag pb2_1 = new TestUtils.TestTag(0x00191100, "pb2_1");
        TestUtils.TestTag pb3_1 = new TestUtils.TestTag(0x00191200, "pb3_1");
        TestUtils.TestTag pb3_2 = new TestUtils.TestTag(0x00191201, "pb3_2");
        TestUtils.TestTag pb3_3 = new TestUtils.TestTag(0x00191202, "pb3_3");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1_1.tag, pb1_1.initialValue);
        dobj.putString( pb2_1.tag, pb2_1.initialValue);
        dobj.putString( pb3_1.tag, pb3_1.initialValue);
        dobj.putString( pb3_2.tag, pb3_2.initialValue);
        dobj.putString( pb3_3.tag, pb3_3.initialValue);

        assertTrue( dobj.contains( pb1_1.tag));
        assertTrue( dobj.contains( pb2_1.tag));
        assertTrue( dobj.contains( pb3_1.tag));
        assertTrue( dobj.contains( pb3_2.tag));
        assertTrue( dobj.contains( pb3_3.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertFalse( dobj.contains( pb1_1.tag));
        assertFalse( dobj.contains( pb2_1.tag));
        assertFalse( dobj.contains( pb3_1.tag));
        assertFalse( dobj.contains( pb3_2.tag));
        assertFalse( dobj.contains( pb3_3.tag));
    }

    /**
     * This data has multiple private blocks, including two blocks in the same group using the same creator id.
     * Remove all except the SIEMENS MEDCOM HEADER2 block.
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testSiemensDataMedcom() throws MizerException {

        String script = "retainPrivateTags[ (0029,{SIEMENS MEDCOM HEADER2}XX)]";

        final DicomObjectI src_dobj = DicomObjectFactory.newInstance(FILE4);

        assertTrue( src_dobj.contains(geis_creator_id));
        assertTrue( src_dobj.contains(geis_data_12));

        assertTrue( src_dobj.contains(siemens_mr_header_creator_id_19));
        assertTrue( src_dobj.contains(siemens_mr_19_data_8));
        assertTrue( src_dobj.contains(siemens_mr_19_data_9));
        assertTrue( src_dobj.contains(siemens_mr_19_data_B));
        assertTrue( src_dobj.contains(siemens_mr_19_data_F));
        assertTrue( src_dobj.contains(siemens_mr_19_data_11));
        assertTrue( src_dobj.contains(siemens_mr_19_data_12));
        assertTrue( src_dobj.contains(siemens_mr_19_data_13));
        assertTrue( src_dobj.contains(siemens_mr_19_data_14));
        assertTrue( src_dobj.contains(siemens_mr_19_data_15));
        assertTrue( src_dobj.contains(siemens_mr_19_data_17));
        assertTrue( src_dobj.contains(siemens_mr_19_data_18));

        assertTrue( src_dobj.contains(siemens_csa_creator_id));
        assertTrue( src_dobj.contains(siemens_medcom_creator_id));
        assertTrue( src_dobj.contains(fuji_12_creator_id));
        assertTrue( src_dobj.contains(fuji_E1_creator_id));

        assertTrue( src_dobj.contains(csa_data_8));
        assertTrue( src_dobj.contains(csa_data_9));
        assertTrue( src_dobj.contains(csa_data_10));
        assertTrue( src_dobj.contains(csa_data_18));
        assertTrue( src_dobj.contains(csa_data_19));
        assertTrue( src_dobj.contains(csa_data_20));

        assertTrue( src_dobj.contains(medcom_data_60));

        assertTrue( src_dobj.contains(fuji_data_1231));
        assertTrue( src_dobj.contains(fuji_data_E131));

        assertTrue( src_dobj.contains(siemens_mr_header_creator_id_51));
        assertTrue( src_dobj.contains(siemens_mr_51_data_8));
        assertTrue( src_dobj.contains(siemens_mr_51_data_9));
        assertTrue( src_dobj.contains(siemens_mr_51_data_A));
        assertTrue( src_dobj.contains(siemens_mr_51_data_C));
        assertTrue( src_dobj.contains(siemens_mr_51_data_D));
        assertTrue( src_dobj.contains(siemens_mr_51_data_E));
        assertTrue( src_dobj.contains(siemens_mr_51_data_F));
        assertTrue( src_dobj.contains(siemens_mr_51_data_11));
        assertTrue( src_dobj.contains(siemens_mr_51_data_12));
        assertTrue( src_dobj.contains(siemens_mr_51_data_13));
        assertTrue( src_dobj.contains(siemens_mr_51_data_16));
        assertTrue( src_dobj.contains(siemens_mr_51_data_17));
        assertTrue( src_dobj.contains(siemens_mr_51_data_19));

        assertTrue( src_dobj.contains(geis_pacs_903_creator_id));
        assertTrue( src_dobj.contains(geis_pacs_903_data_10));
        assertTrue( src_dobj.contains(geis_pacs_903_data_11));
        assertTrue( src_dobj.contains(geis_pacs_903_data_12));

        assertTrue( src_dobj.contains(geis_905_creator_id));
        assertTrue( src_dobj.contains(geis_905_data_30));

        assertTrue( src_dobj.contains(geis_7FD1_creator_id));
        assertTrue( src_dobj.contains(geis_7FD1_data_30));
        assertTrue( src_dobj.contains(geis_7FD1_data_40));
        assertTrue( src_dobj.contains(geis_7FD1_data_50));
        assertTrue( src_dobj.contains(geis_7FD1_data_60));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        final DicomObjectI result_dobj = sa.apply(src_dobj);

        assertFalse( result_dobj.contains(geis_creator_id));
        assertFalse( result_dobj.contains(geis_data_12));

        assertFalse( result_dobj.contains(siemens_mr_header_creator_id_19));
        assertFalse( result_dobj.contains(siemens_mr_19_data_8));
        assertFalse( result_dobj.contains(siemens_mr_19_data_9));
        assertFalse( result_dobj.contains(siemens_mr_19_data_B));
        assertFalse( result_dobj.contains(siemens_mr_19_data_F));
        assertFalse( result_dobj.contains(siemens_mr_19_data_11));
        assertFalse( result_dobj.contains(siemens_mr_19_data_12));
        assertFalse( result_dobj.contains(siemens_mr_19_data_13));
        assertFalse( result_dobj.contains(siemens_mr_19_data_14));
        assertFalse( result_dobj.contains(siemens_mr_19_data_15));
        assertFalse( result_dobj.contains(siemens_mr_19_data_17));
        assertFalse( result_dobj.contains(siemens_mr_19_data_18));

        assertFalse( result_dobj.contains(siemens_csa_creator_id));
        assertTrue( result_dobj.contains(siemens_medcom_creator_id));
        assertFalse( result_dobj.contains(fuji_12_creator_id));
        assertFalse( result_dobj.contains(fuji_E1_creator_id));

        assertFalse( result_dobj.contains(csa_data_8));
        assertFalse( result_dobj.contains(csa_data_9));
        assertFalse( result_dobj.contains(csa_data_10));
        assertFalse( result_dobj.contains(csa_data_18));
        assertFalse( result_dobj.contains(csa_data_19));
        assertFalse( result_dobj.contains(csa_data_20));

        assertTrue( result_dobj.contains(medcom_data_60));

        assertFalse( result_dobj.contains(fuji_data_1231));
        assertFalse( result_dobj.contains(fuji_data_E131));

        assertFalse( result_dobj.contains(siemens_mr_header_creator_id_51));
        assertFalse( result_dobj.contains(siemens_mr_51_data_8));
        assertFalse( result_dobj.contains(siemens_mr_51_data_9));
        assertFalse( result_dobj.contains(siemens_mr_51_data_A));
        assertFalse( result_dobj.contains(siemens_mr_51_data_C));
        assertFalse( result_dobj.contains(siemens_mr_51_data_D));
        assertFalse( result_dobj.contains(siemens_mr_51_data_E));
        assertFalse( result_dobj.contains(siemens_mr_51_data_F));
        assertFalse( result_dobj.contains(siemens_mr_51_data_11));
        assertFalse( result_dobj.contains(siemens_mr_51_data_12));
        assertFalse( result_dobj.contains(siemens_mr_51_data_13));
        assertFalse( result_dobj.contains(siemens_mr_51_data_16));
        assertFalse( result_dobj.contains(siemens_mr_51_data_17));
        assertFalse( result_dobj.contains(siemens_mr_51_data_19));

        assertFalse( result_dobj.contains(geis_pacs_903_creator_id));
        assertFalse( result_dobj.contains(geis_pacs_903_data_10));
        assertFalse( result_dobj.contains(geis_pacs_903_data_11));
        assertFalse( result_dobj.contains(geis_pacs_903_data_12));

        assertFalse( result_dobj.contains(geis_905_creator_id));
        assertFalse( result_dobj.contains(geis_905_data_30));

        assertFalse( result_dobj.contains(geis_7FD1_creator_id));
        assertFalse( result_dobj.contains(geis_7FD1_data_30));
        assertFalse( result_dobj.contains(geis_7FD1_data_40));
        assertFalse( result_dobj.contains(geis_7FD1_data_50));
        assertFalse( result_dobj.contains(geis_7FD1_data_60));
    }

    @Test
    public void testSiemensData() throws MizerException {

        String script = "retainPrivateTags[ (0029,{SIEMENS CSA HEADER}XX)]";

        final DicomObjectI src_dobj = DicomObjectFactory.newInstance(FILE4);

        assertTrue( src_dobj.contains(geis_creator_id));
        assertTrue( src_dobj.contains(geis_data_12));

        assertTrue( src_dobj.contains(siemens_mr_header_creator_id_19));
        assertTrue( src_dobj.contains(siemens_mr_19_data_8));
        assertTrue( src_dobj.contains(siemens_mr_19_data_9));
        assertTrue( src_dobj.contains(siemens_mr_19_data_B));
        assertTrue( src_dobj.contains(siemens_mr_19_data_F));
        assertTrue( src_dobj.contains(siemens_mr_19_data_11));
        assertTrue( src_dobj.contains(siemens_mr_19_data_12));
        assertTrue( src_dobj.contains(siemens_mr_19_data_13));
        assertTrue( src_dobj.contains(siemens_mr_19_data_14));
        assertTrue( src_dobj.contains(siemens_mr_19_data_15));
        assertTrue( src_dobj.contains(siemens_mr_19_data_17));
        assertTrue( src_dobj.contains(siemens_mr_19_data_18));

        assertTrue( src_dobj.contains(siemens_csa_creator_id));
        assertTrue( src_dobj.contains(siemens_medcom_creator_id));
        assertTrue( src_dobj.contains(fuji_12_creator_id));
        assertTrue( src_dobj.contains(fuji_E1_creator_id));

        assertTrue( src_dobj.contains(csa_data_8));
        assertTrue( src_dobj.contains(csa_data_9));
        assertTrue( src_dobj.contains(csa_data_10));
        assertTrue( src_dobj.contains(csa_data_18));
        assertTrue( src_dobj.contains(csa_data_19));
        assertTrue( src_dobj.contains(csa_data_20));

        assertTrue( src_dobj.contains(medcom_data_60));

        assertTrue( src_dobj.contains(fuji_data_1231));
        assertTrue( src_dobj.contains(fuji_data_E131));

        assertTrue( src_dobj.contains(siemens_mr_header_creator_id_51));
        assertTrue( src_dobj.contains(siemens_mr_51_data_8));
        assertTrue( src_dobj.contains(siemens_mr_51_data_9));
        assertTrue( src_dobj.contains(siemens_mr_51_data_A));
        assertTrue( src_dobj.contains(siemens_mr_51_data_C));
        assertTrue( src_dobj.contains(siemens_mr_51_data_D));
        assertTrue( src_dobj.contains(siemens_mr_51_data_E));
        assertTrue( src_dobj.contains(siemens_mr_51_data_F));
        assertTrue( src_dobj.contains(siemens_mr_51_data_11));
        assertTrue( src_dobj.contains(siemens_mr_51_data_12));
        assertTrue( src_dobj.contains(siemens_mr_51_data_13));
        assertTrue( src_dobj.contains(siemens_mr_51_data_16));
        assertTrue( src_dobj.contains(siemens_mr_51_data_17));
        assertTrue( src_dobj.contains(siemens_mr_51_data_19));

        assertTrue( src_dobj.contains(geis_pacs_903_creator_id));
        assertTrue( src_dobj.contains(geis_pacs_903_data_10));
        assertTrue( src_dobj.contains(geis_pacs_903_data_11));
        assertTrue( src_dobj.contains(geis_pacs_903_data_12));

        assertTrue( src_dobj.contains(geis_905_creator_id));
        assertTrue( src_dobj.contains(geis_905_data_30));

        assertTrue( src_dobj.contains(geis_7FD1_creator_id));
        assertTrue( src_dobj.contains(geis_7FD1_data_30));
        assertTrue( src_dobj.contains(geis_7FD1_data_40));
        assertTrue( src_dobj.contains(geis_7FD1_data_50));
        assertTrue( src_dobj.contains(geis_7FD1_data_60));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        final DicomObjectI result_dobj = sa.apply(src_dobj);

        assertFalse( result_dobj.contains(geis_creator_id));
        assertFalse( result_dobj.contains(geis_data_12));

        assertFalse( result_dobj.contains(siemens_mr_header_creator_id_19));
        assertFalse( result_dobj.contains(siemens_mr_19_data_8));
        assertFalse( result_dobj.contains(siemens_mr_19_data_9));
        assertFalse( result_dobj.contains(siemens_mr_19_data_B));
        assertFalse( result_dobj.contains(siemens_mr_19_data_F));
        assertFalse( result_dobj.contains(siemens_mr_19_data_11));
        assertFalse( result_dobj.contains(siemens_mr_19_data_12));
        assertFalse( result_dobj.contains(siemens_mr_19_data_13));
        assertFalse( result_dobj.contains(siemens_mr_19_data_14));
        assertFalse( result_dobj.contains(siemens_mr_19_data_15));
        assertFalse( result_dobj.contains(siemens_mr_19_data_17));
        assertFalse( result_dobj.contains(siemens_mr_19_data_18));

        assertTrue( result_dobj.contains(siemens_csa_creator_id));
        assertFalse( result_dobj.contains(siemens_medcom_creator_id));
        assertFalse( result_dobj.contains(fuji_12_creator_id));
        assertFalse( result_dobj.contains(fuji_E1_creator_id));

        assertTrue( result_dobj.contains(csa_data_8));
        assertTrue( result_dobj.contains(csa_data_9));
        assertTrue( result_dobj.contains(csa_data_10));
        assertTrue( result_dobj.contains(csa_data_18));
        assertTrue( result_dobj.contains(csa_data_19));
        assertTrue( result_dobj.contains(csa_data_20));

        assertFalse( result_dobj.contains(medcom_data_60));

        assertFalse( result_dobj.contains(fuji_data_1231));
        assertFalse( result_dobj.contains(fuji_data_E131));

        assertFalse( result_dobj.contains(siemens_mr_header_creator_id_51));
        assertFalse( result_dobj.contains(siemens_mr_51_data_8));
        assertFalse( result_dobj.contains(siemens_mr_51_data_9));
        assertFalse( result_dobj.contains(siemens_mr_51_data_A));
        assertFalse( result_dobj.contains(siemens_mr_51_data_C));
        assertFalse( result_dobj.contains(siemens_mr_51_data_D));
        assertFalse( result_dobj.contains(siemens_mr_51_data_E));
        assertFalse( result_dobj.contains(siemens_mr_51_data_F));
        assertFalse( result_dobj.contains(siemens_mr_51_data_11));
        assertFalse( result_dobj.contains(siemens_mr_51_data_12));
        assertFalse( result_dobj.contains(siemens_mr_51_data_13));
        assertFalse( result_dobj.contains(siemens_mr_51_data_16));
        assertFalse( result_dobj.contains(siemens_mr_51_data_17));
        assertFalse( result_dobj.contains(siemens_mr_51_data_19));

        assertFalse( result_dobj.contains(geis_pacs_903_creator_id));
        assertFalse( result_dobj.contains(geis_pacs_903_data_10));
        assertFalse( result_dobj.contains(geis_pacs_903_data_11));
        assertFalse( result_dobj.contains(geis_pacs_903_data_12));

        assertFalse( result_dobj.contains(geis_905_creator_id));
        assertFalse( result_dobj.contains(geis_905_data_30));

        assertFalse( result_dobj.contains(geis_7FD1_creator_id));
        assertFalse( result_dobj.contains(geis_7FD1_data_30));
        assertFalse( result_dobj.contains(geis_7FD1_data_40));
        assertFalse( result_dobj.contains(geis_7FD1_data_50));
        assertFalse( result_dobj.contains(geis_7FD1_data_60));
    }

    /**
     * This data from Philips has at least two private blocks and
     * a combination or normal private elements and private sequence elements.
     * Remove all except a fictional block should remove all of the Philips elements.
     * Note that we do not test each private element.
     *
     * @throws MizerException unexpected exception
     */
    @Test
    public void testPhilipsSequence() throws MizerException {

        String script = "retainPrivateTags[ (0029,{FICTION}XX)]";

        DicomObjectI dobj = DicomObjectFactory.newInstance(de11);

        assertTrue( dobj.contains(philips_mr_header_creator_id_2001));
        assertTrue( dobj.contains(philips_mr_header_creator_id_2005));
        assertTrue( dobj.contains(0x2001105F));

        assertTrue( dobj.contains(0x20051400));
        assertTrue( dobj.contains(0x20051401));
        assertTrue( dobj.contains(0x20051402));
        assertTrue( dobj.contains(0x20051403));
        assertTrue( dobj.contains(0x2005140E));
        assertTrue( dobj.contains(0x2005140F));
        assertTrue( dobj.contains(0x20051414));
        assertTrue( dobj.contains(0x20051415));

        final BaseScriptApplicator sa = new BaseScriptApplicator(bytes( script));
        dobj = sa.apply(dobj);

        assertFalse( dobj.contains(0x2001105F));

        assertFalse( dobj.contains(0x20051400));
        assertFalse( dobj.contains(0x20051401));
        assertFalse( dobj.contains(0x20051402));
        assertFalse( dobj.contains(0x20051403));
        assertFalse( dobj.contains(0x2005140E));
        assertFalse( dobj.contains(0x2005140F));
        assertFalse( dobj.contains(0x20051414));
        assertFalse( dobj.contains(0x20051415));
    }

    @Test
    public void testDE11() throws MizerException, IOException {
        String script = "retainPrivateTags[ (0029,{FICTION}XX)]";

        DicomObjectI dobj = DicomObjectFactory.newInstance(de11);

        assertTrue( numberOfPvtTags(dobj) > 0);

        final BaseScriptApplicator sa = new BaseScriptApplicator(bytes( script));
        dobj = sa.apply(dobj);

        assertEquals(0, numberOfPvtTags(dobj));

    }


    private final int geis_creator_id = 0x00090010;
    private final int geis_data_12 = 0x00091012;

    private final int siemens_mr_header_creator_id_19 = 0x00190010;
    private final int siemens_mr_19_data_8 = 0x00191008;
    private final int siemens_mr_19_data_9 = 0x00191009;
    private final int siemens_mr_19_data_B = 0x0019100B;
    private final int siemens_mr_19_data_F = 0x0019100F;
    private final int siemens_mr_19_data_11 = 0x00191011;
    private final int siemens_mr_19_data_12 = 0x00191012;
    private final int siemens_mr_19_data_13 = 0x00191013;
    private final int siemens_mr_19_data_14 = 0x00191014;
    private final int siemens_mr_19_data_15 = 0x00191015;
    private final int siemens_mr_19_data_17 = 0x00191017;
    private final int siemens_mr_19_data_18 = 0x00191018;

    private final int siemens_csa_creator_id = 0x00290010;
    private final int siemens_medcom_creator_id = 0x00290011;
    private final int fuji_12_creator_id = 0x00290012;
    private final int fuji_E1_creator_id = 0x002900E1;

    private final int csa_data_8 = 0x00291008;
    private final int csa_data_9 = 0x00291009;
    private final int csa_data_10 = 0x00291010;
    private final int csa_data_18 = 0x00291018;
    private final int csa_data_19 = 0x00291019;
    private final int csa_data_20 = 0x00291020;

    private final int medcom_data_60 = 0x00291160;

    private final int fuji_data_1231 = 0x00291231;
    private final int fuji_data_E131 = 0x0029E131;

    private final int siemens_mr_header_creator_id_51 = 0x00510010;
    private final int siemens_mr_51_data_8 = 0x00511008;
    private final int siemens_mr_51_data_9 = 0x00511009;
    private final int siemens_mr_51_data_A = 0x0051100A;
    private final int siemens_mr_51_data_C = 0x0051100C;
    private final int siemens_mr_51_data_D = 0x0051100D;
    private final int siemens_mr_51_data_E = 0x0051100E;
    private final int siemens_mr_51_data_F = 0x0051100F;
    private final int siemens_mr_51_data_11 = 0x00511011;
    private final int siemens_mr_51_data_12 = 0x00511012;
    private final int siemens_mr_51_data_13 = 0x00511013;
    private final int siemens_mr_51_data_16 = 0x00511016;
    private final int siemens_mr_51_data_17 = 0x00511017;
    private final int siemens_mr_51_data_19 = 0x00511019;

    private final int geis_pacs_903_creator_id = 0x09030010;
    private final int geis_pacs_903_data_10 = 0x09031010;
    private final int geis_pacs_903_data_11 = 0x09031011;
    private final int geis_pacs_903_data_12 = 0x09031012;

    private final int geis_905_creator_id = 0x09050010;
    private final int geis_905_data_30 = 0x09051030;

    private final int geis_7FD1_creator_id = 0x7FD10010;
    private final int geis_7FD1_data_30 = 0x7FD11030;
    private final int geis_7FD1_data_40 = 0x7FD11040;
    private final int geis_7FD1_data_50 = 0x7FD11050;
    private final int geis_7FD1_data_60 = 0x7FD11060;

    private final int philips_mr_header_creator_id_2001 = 0x20010010;
    private final int philips_2001_data_5F = 0x2001105F;

    private final int philips_mr_header_creator_id_2005 = 0x20050010;

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

    /**
     * This data is created to mimic actual CT data.
     *
     * Normal private tags with creator IDs
     * Private tags without creator IDs
     * Private sequence tag with creator ID containing private tags and private sequence tags without creator IDs.
     *
     */
    @Test
    public void testProdCT() {

        try {
            String script = "retainPrivateTags[ (0029,{SIEMENS_MEDCOM_HEADER_ID29}XX)]";

            DicomObjectI dobj = createTestObject();

            assertEquals(dobj.getString(MODALITY), "CT");

            assertTrue( dobj.contains(PATIENT_NAME));
            assertTrue( dobj.contains(SEQ1_1));
            assertTrue( dobj.contains(SEQ1_2));
            assertTrue( dobj.contains(SEQ1_SEQ1_1));
            assertTrue( dobj.contains(SEQ1_SEQ1_2));
            assertTrue( dobj.contains(SPI_RELEASE_1_ID9));
            assertTrue( dobj.contains(EMAGEON_STUDY_HOME_ID));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_ID));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_00));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_00_13));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_00_15));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_00_15_16));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_00_15_17));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_00_15_18));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_00_15_19));
            assertTrue( dobj.contains(EMAGEON_JPEG2K_INFO_01));
            assertTrue( dobj.contains(orphan0));
            assertTrue( dobj.contains(orphan2));
            assertTrue( dobj.contains(SPI_RELEASE_1_ID11));
            assertTrue( dobj.contains(SPI_RELEASE_1_ID11_10));
            assertTrue( dobj.contains(SIEMENS_MEDCOM_HEADER_ID29));
            assertTrue( dobj.contains(SIEMENS_MEDCOM_OOG_ID29));
            assertTrue( dobj.contains(SIEMENS_MEDCOM_OOG_ID29_08));
            assertTrue( dobj.contains(SIEMENS_MEDCOM_OOG_ID29_09));
            assertTrue( dobj.contains(SIEMENS_MEDCOM_OOG_ID29_10));
            assertTrue( dobj.contains(SIENET_ID91));
            assertTrue( dobj.contains(SIENET_ID91_20));
            assertTrue( dobj.contains(SIENET_ID95));
            assertTrue( dobj.contains(SIENET_ID95_10));
            assertTrue( dobj.contains(SIENET_ID97));
            assertTrue( dobj.contains(SIENET_ID97_03));
            assertTrue( dobj.contains(SIENET_ID99));
            assertTrue( dobj.contains(SIENET_ID99_02));
            assertTrue( dobj.contains(SIENET_ID99_05));

            final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
            dobj = sa.apply(dobj);

            assertEquals(dobj.getString(MODALITY), "CT");

            assertTrue( dobj.contains(PATIENT_NAME));
            assertTrue( dobj.contains(SEQ1_1));
            assertTrue( dobj.contains(SEQ1_2));
            assertTrue( dobj.contains(SEQ1_SEQ1_1));
            assertTrue( dobj.contains(SEQ1_SEQ1_2));
            assertFalse( dobj.contains(SPI_RELEASE_1_ID9));
            assertFalse( dobj.contains(EMAGEON_STUDY_HOME_ID));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_ID));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_00));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_00_13));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_00_15));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_00_15_16));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_00_15_17));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_00_15_18));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_00_15_19));
            assertFalse( dobj.contains(EMAGEON_JPEG2K_INFO_01));
            assertFalse( dobj.contains(orphan0));
            assertFalse( dobj.contains(orphan2));
            assertFalse( dobj.contains(SPI_RELEASE_1_ID11));
            assertFalse( dobj.contains(SPI_RELEASE_1_ID11_10));
            assertTrue( dobj.contains(SIEMENS_MEDCOM_HEADER_ID29));
            assertFalse( dobj.contains(SIEMENS_MEDCOM_OOG_ID29));
            assertFalse( dobj.contains(SIEMENS_MEDCOM_OOG_ID29_08));
            assertFalse( dobj.contains(SIEMENS_MEDCOM_OOG_ID29_09));
            assertFalse( dobj.contains(SIEMENS_MEDCOM_OOG_ID29_10));
            assertFalse( dobj.contains(SIENET_ID91));
            assertFalse( dobj.contains(SIENET_ID91_20));
            assertFalse( dobj.contains(SIENET_ID95));
            assertFalse( dobj.contains(SIENET_ID95_10));
            assertFalse( dobj.contains(SIENET_ID97));
            assertFalse( dobj.contains(SIENET_ID97_03));
            assertFalse( dobj.contains(SIENET_ID99));
            assertFalse( dobj.contains(SIENET_ID99_02));
            assertFalse( dobj.contains(SIENET_ID99_05));

        }
        catch( Exception e) {
            e.printStackTrace();
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    private DicomObjectI createTestObject() {
        final DicomObjectI src_dobj = DicomObjectFactory.newInstance();

        src_dobj.putString( MODALITY, "CT");
        src_dobj.putString( PATIENT_NAME, "PATIENT_NAME");
        src_dobj.putString( SEQ1_1, "SEQ1_1");
        src_dobj.putString( SEQ1_2, "SEQ1_2");
        src_dobj.putString( SEQ1_SEQ1_1, "SEQ1_SEQ1_1");
        src_dobj.putString( SEQ1_SEQ1_2, "SEQ1_SEQ1_2");

        src_dobj.putString( SPI_RELEASE_1_ID9, "SPI RELEASE 1");
        src_dobj.putString( EMAGEON_STUDY_HOME_ID, "EMAGEON STUDY HOME");
        src_dobj.putString( EMAGEON_JPEG2K_INFO_ID, "EMAGEON JPEG2K INFO");

        src_dobj.putString( EMAGEON_JPEG2K_INFO_00, "EMAGEON_JPEG2K_INFO_00");

        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_13, "EMAGEON_JPEG2K_INFO_00_13");
        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15, "EMAGEON_JPEG2K_INFO_00_15");
        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15_16, "EMAGEON_JPEG2K_INFO_00_15_16");
        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15_17, "EMAGEON_JPEG2K_INFO_00_15_17");
        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15_18, "EMAGEON_JPEG2K_INFO_00_15_18");
        src_dobj.putString( EMAGEON_JPEG2K_INFO_00_15_19, "EMAGEON_JPEG2K_INFO_00_15_19");

        src_dobj.putString( EMAGEON_JPEG2K_INFO_01, "EMAGEON_JPEG2K_INFO_01");

        src_dobj.putString( orphan0, "orphan0");
        src_dobj.putString( orphan2, "orphan2");

        src_dobj.putString( SPI_RELEASE_1_ID11, "SPI_RELEASE_1_ID11");
        src_dobj.putString( SPI_RELEASE_1_ID11_10, "SPI_RELEASE_1_ID11_10");

        src_dobj.putString( SIEMENS_MEDCOM_HEADER_ID29, "SIEMENS_MEDCOM_HEADER_ID29");
        src_dobj.putString( SIEMENS_MEDCOM_OOG_ID29, "SIEMENS_MEDCOM_OOG_ID29");

        src_dobj.putString( SIEMENS_MEDCOM_HEADER_ID29_31, "SIEMENS_MEDCOM_HEADER_ID29_31");
        src_dobj.putString( SIEMENS_MEDCOM_HEADER_ID29_34, "SIEMENS_MEDCOM_HEADER_ID29_34");
        src_dobj.putString( SIEMENS_MEDCOM_OOG_ID29_08, "SIEMENS_MEDCOM_OOG_ID29_08");
        src_dobj.putString( SIEMENS_MEDCOM_OOG_ID29_09, "SIEMENS_MEDCOM_OOG_ID29_09");
        src_dobj.putString( SIEMENS_MEDCOM_OOG_ID29_10, "SIEMENS_MEDCOM_OOG_ID29_10");

        src_dobj.putString( SIENET_ID91, "SIENET_ID91");
        src_dobj.putString( SIENET_ID91_20, "SIENET_ID91_20");

        src_dobj.putString( SIENET_ID95, "SIENET_ID95");
        src_dobj.putString( SIENET_ID95_10, "SIENET_ID95_10");

        src_dobj.putString( SIENET_ID97, "SIENET_ID97");
        src_dobj.putString( SIENET_ID97_03, "SIEMENS_MEDCOM_OOG_ID29");

        src_dobj.putString( SIENET_ID99, "SIENET_ID99");
        src_dobj.putString( SIENET_ID99_02, "SIENET_ID99_02");
        src_dobj.putString( SIENET_ID99_05, "SIENET_ID99_05");

        return src_dobj;
    }

    private final static int[] MODALITY         = {0x00080060};

    private final static int[] PATIENT_NAME     = {0x00100010};

    private final static int[] SEQ1_1           = {0x00080066,0,0x00100010};
    private final static int[] SEQ1_2           = {0x00080066,0,0x00100011};
    private final static int[] SEQ1_SEQ1_1      = {0x00080066,0,0x00100020,0,0x00100010};
    private final static int[] SEQ1_SEQ1_2      = {0x00080066,0,0x00100020,0,0x00100011};


    private final static int[] SPI_RELEASE_1_ID9      = {0x00090010};
    private final static int[] EMAGEON_STUDY_HOME_ID  = {0x00090011};
    private final static int[] EMAGEON_JPEG2K_INFO_ID = {0x00090012};

    private final static int[] SPI_RELEASE_1_15      = {0x00091015};
    private final static int[] EMAGEON_STUDY_HOME_00 = {0x00091100};
    private final static int[] EMAGEON_STUDY_HOME_01 = {0x00091101};

    private final static int[] EMAGEON_JPEG2K_INFO_00 = {0x00091200};

    private final static int[] EMAGEON_JPEG2K_INFO_00_13    = {0x00091200,0,0x00232013};
    private final static int[] EMAGEON_JPEG2K_INFO_00_15    = {0x00091200,0,0x00232015};
    private final static int[] EMAGEON_JPEG2K_INFO_00_15_16 = {0x00091200,0,0x00232015,0,0x00232016};
    private final static int[] EMAGEON_JPEG2K_INFO_00_15_17 = {0x00091200,0,0x00232015,0,0x00232017};
    private final static int[] EMAGEON_JPEG2K_INFO_00_15_18 = {0x00091200,0,0x00232015,0,0x00232018};
    private final static int[] EMAGEON_JPEG2K_INFO_00_15_19 = {0x00091200,0,0x00232015,0,0x00232019};

    private final static int[] EMAGEON_JPEG2K_INFO_01 = {0x00091201};

    private final static int[] orphan0 = {0x00097700};
    private final static int[] orphan2 = {0x00097702};

    private final static int[] SPI_RELEASE_1_ID11    = {0x00110010};
    private final static int[] SPI_RELEASE_1_ID11_10 = {0x00111010};

    private final static int[] SIEMENS_MEDCOM_HEADER_ID29 = {0x00290010};
    private final static int[] SIEMENS_MEDCOM_OOG_ID29    = {0x00290011};

    private final static int[] SIEMENS_MEDCOM_HEADER_ID29_31 = {0x00291031};
    private final static int[] SIEMENS_MEDCOM_HEADER_ID29_34 = {0x00291034};
    private final static int[] SIEMENS_MEDCOM_OOG_ID29_08    = {0x00291108};
    private final static int[] SIEMENS_MEDCOM_OOG_ID29_09    = {0x00291109};
    private final static int[] SIEMENS_MEDCOM_OOG_ID29_10    = {0x00291110};

    private final static int[] SIENET_ID91    = {0x00910010};
    private final static int[] SIENET_ID91_20 = {0x00911020};

    private final static int[] SIENET_ID95    = {0x00950010};
    private final static int[] SIENET_ID95_10 = {0x00951010};

    private final static int[] SIENET_ID97    = {0x00970010};
    private final static int[] SIENET_ID97_03 = {0x00971003};

    private final static int[] SIENET_ID99    = {0x00990010};
    private final static int[] SIENET_ID99_02 = {0x00991002};
    private final static int[] SIENET_ID99_05 = {0x00991005};

    public String[] listPvtTags(DicomObjectI dobj) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream os = new PrintStream( baos)) {
            DicomObjectTagVisitor visitor = new DumpDicomPvtTagVisitor(dobj, os);
            visitor.visit(dobj);
        }
        return baos.toString().split("\\R");
    }

    public int numberOfPvtTags(DicomObjectI dobj) {
        String[] strings = listPvtTags( dobj);
        if( strings.length == 1) {
            return (strings[0].isEmpty())? 0: 1;
        }
        return strings.length;
    }

}
