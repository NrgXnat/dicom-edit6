/*
 * DicomEdit: TestAssignmentStatement
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.dicomedit.TestUtils.TestSeqTag;
import org.nrg.dicom.dicomedit.TestUtils.TestTag;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;
import static org.nrg.dicom.dicomedit.TestUtils.put;

/**
 * Run tests of assignment-if-exists statements.
 *
 */
public class TestAssignIfExistsStatement {

    @Test
    public void testAssignToNonExistingPublicTag() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag( 0x00080080, "Some Institution");
        TestTag t2 = new TestTag( 0x00100010, "PatientName");

        put( dobj, t1);

        assertEquals( t1.value, dobj.getString( t1.tag));
        assertFalse( dobj.contains(t2.tag));

        String script = "(0010,0010) ?= \"snafu\"";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1.value, dobj.getString( t1.tag));
        assertFalse( dobj.contains(t2.tag));
    }

    @Test
    public void testAssignToExistingPublicTag() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag( 0x00080080, "Some Institution");
        TestTag t2 = new TestTag( 0x00100010, "PatientName");

        put( dobj, t1);
        put( dobj, t2);

        assertEquals( t1.value, dobj.getString( t1.tag));
        assertEquals( t2.value, dobj.getString( t2.tag));

        String script = "(0010,0010) ?= \"snafu\"";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1.value, dobj.getString( t1.tag));
        assertEquals( "snafu", dobj.getString( t2.tag));
    }

    @Test
    public void testAssignToExistingSequenceItem() throws MizerException {
        TestSeqTag t1_0_t1 = new TestSeqTag(new int[]{0x00420010,0,0x00100010}, "t1_0_t1");
        TestSeqTag t1_1_t1 = new TestSeqTag(new int[]{0x00420010,1,0x00100010}, "t1_1_t1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        put( dobj, t1_0_t1);
        put( dobj, t1_1_t1);

        assertEquals( t1_0_t1.value, dobj.getString( t1_0_t1.tag));
        assertEquals( t1_1_t1.value, dobj.getString( t1_1_t1.tag));

        String script = "(0042,0010)[1]/(0010,0010) ?= \"snafu\"";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1_0_t1.value, dobj.getString( t1_0_t1.tag));
        assertEquals( "snafu", dobj.getString( t1_1_t1.tag));
    }

    @Test
    public void testAssignToNonExistingSequenceItem() throws MizerException {
        TestSeqTag t1_0_t1 = new TestSeqTag(new int[]{0x00420010,0,0x00100010}, "t1_0_t1");
        TestSeqTag t1_1_t1 = new TestSeqTag(new int[]{0x00420010,1,0x00100010}, "t1_1_t1");
        TestSeqTag t1_2_t1 = new TestSeqTag(new int[]{0x00420010,2,0x00100010}, "t1_2_t1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        put( dobj, t1_0_t1);
        put( dobj, t1_1_t1);

        assertEquals( t1_0_t1.value, dobj.getString( t1_0_t1.tag));
        assertEquals( t1_1_t1.value, dobj.getString( t1_1_t1.tag));
        assertFalse(dobj.contains( t1_2_t1.tag));

        String script = "(0042,0010)[2]/(0010,0010) ?= \"snafu\"";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1_0_t1.value, dobj.getString( t1_0_t1.tag));
        assertEquals( t1_1_t1.value, dobj.getString( t1_1_t1.tag));
        assertFalse(dobj.contains( t1_2_t1.tag));
    }

    @Test
    public void testAssignToExistingPrivateTag() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t = new TestTag( 0x00100010, "t");
        TestTag pc = new TestTag( 0x00190010, "GE creator ID");
        TestTag p1 = new TestTag( 0x00191022, "p1");

        put( dobj, t);
        put( dobj, pc);
        put( dobj, p1);

        assertEquals( t.value, dobj.getString( t.tag));
        assertEquals( pc.value, dobj.getString( pc.tag));
        assertEquals( p1.value, dobj.getString( p1.tag));

        String script = "(0019,{GE creator ID}22) ?= \"snafu\"";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t.value, dobj.getString( t.tag));
        assertEquals( pc.value, dobj.getString( pc.tag));
        assertEquals( "snafu", dobj.getString( p1.tag));
    }

    @Test
    public void testAssignToNotExistingPrivateTag() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t = new TestTag( 0x00100010, "t");
        TestTag pc = new TestTag( 0x00190010, "GE creator ID");
        TestTag p1 = new TestTag( 0x00191022, "p1");
        TestTag p2 = new TestTag( 0x00191044, "p2");

        put( dobj, t);
        put( dobj, pc);
        put( dobj, p1);

        assertEquals( t.value, dobj.getString( t.tag));
        assertEquals( pc.value, dobj.getString( pc.tag));
        assertEquals( p1.value, dobj.getString( p1.tag));
        assertFalse( dobj.contains( p2.tag));

        String script = "(0019,{GE creator ID}44) ?= \"snafu\"";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t.value, dobj.getString( t.tag));
        assertEquals( pc.value, dobj.getString( pc.tag));
        assertEquals( p1.value, dobj.getString( p1.tag));
        assertFalse( dobj.contains( p2.tag));
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
