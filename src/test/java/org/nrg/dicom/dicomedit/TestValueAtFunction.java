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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.nrg.dicom.dicomedit.TestUtils.*;

/**
 * valueAt function tests.
 *
 */
public class TestValueAtFunction {

    @Test
    public void testSimpleTagPath() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag tag1 = new TestTag(0x00080080, "fubar");
        TestTag tag2 = new TestTag(0x00100020, "patient", "fubar");
        put( dobj, tag1);
        put( dobj, tag2);
        assertEquals( tag1.initialValue, dobj.getString(tag1.tag));
        assertEquals( tag2.initialValue, dobj.getString(tag2.tag));

        final String script = "(0010,0020) := valueAt[(0008,0080)]\n";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply(dobj).getDicomObject();

        assertEquals( tag1.postValue, dobj.getString(tag1.tag));
        assertEquals( tag2.postValue, dobj.getString(tag2.tag));
    }

    @Test
    public void testNonSingularTagPath() throws MizerException {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag tag1 = new TestTag(0x00080080, "fubar");
            TestTag tag2 = new TestTag(0x00100020, "patient", "fubar");
            put(dobj, tag1);
            put(dobj, tag2);
            assertEquals(tag1.initialValue, dobj.getString(tag1.tag));
            assertEquals(tag2.initialValue, dobj.getString(tag2.tag));

            final String script = "(0010,0020) := valueAt[(0008,008X)]\n";
            final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
            dobj = sa.apply(dobj).getDicomObject();
        } catch (ScriptEvaluationRuntimeException e) {
            assertTrue(e.getMessage().contains("requires a singular TagPath") );
        }
    }

    @Test
    public void testTooManyTagPaths() throws MizerException {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag tag1 = new TestTag(0x00080080, "fubar");
            TestTag tag2 = new TestTag(0x00100020, "patient", "fubar");
            put(dobj, tag1);
            put(dobj, tag2);
            assertEquals(tag1.initialValue, dobj.getString(tag1.tag));
            assertEquals(tag2.initialValue, dobj.getString(tag2.tag));

            final String script = "(0010,0020) := valueAt[(0008,0080), (0010,0010)]\n";
            final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
            dobj = sa.apply(dobj).getDicomObject();
        } catch (ScriptEvaluationRuntimeException e) {
            assertTrue(e.getMessage().contains("requires a single TagPath") );
        }
    }

}
