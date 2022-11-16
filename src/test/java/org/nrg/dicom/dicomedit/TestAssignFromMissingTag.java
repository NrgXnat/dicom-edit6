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
import org.nrg.dicom.dicomedit.TestUtils.TestTag;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;
import static org.nrg.dicom.dicomedit.TestUtils.put;

/**
 * Run test of assignment from missing tag.
 *
 */
public class TestAssignFromMissingTag {

    /**
     * Test date shift in simple tags.
     *
     * @throws MizerException
     */
    @Test
    public void testSimpleTags() throws MizerException {

        String script = "(0010,0010) := (0010,0088)";

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag( 0x00100010, "PatientName");
        TestTag t2 = new TestTag( 0x00100088, "not used");
        put( dobj, t1);

        assertEquals( t1.value, dobj.getString(t1.tag));
        assertFalse( dobj.contains( t2.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply( dobj);

        String expectedValue = "";
        assertEquals( expectedValue, dobj.getString(t1.tag));
        assertFalse( dobj.contains( t2.tag));
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
