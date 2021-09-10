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
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Run tests for issue DE-10 (Attempting to access elements with private creator IDs that do not exist in the
 * DICOM object cause DicomEdit to create the IDs).
 *
 */
public class TestMagicCaret {

    /**
     * Test for DE10.
     *
     * @throws MizerException
     */
    @Test
    public void testHappy() throws MizerException {

        String script =
                "sPatientName := (0010,0010)" +
                "sPatientName = \"DAN^SAMBER^^^\" ? (0010,0010) := \"Handsome!\" : (0010,0010) := \"Ugly!!\"\n";

        final DicomObjectI src_dobj = createTestObject();

        assertEquals( src_dobj.getString( p0), "DAN^SAMBER^^^");

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        final DicomObjectI result_dobj = sa.apply(src_dobj);

        assertEquals( src_dobj.getString( p0), "Handsome!");
    }


    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

    private DicomObjectI createTestObject() {
        final DicomObjectI src_dobj = DicomObjectFactory.newInstance();

        src_dobj.putString(p0, "DAN^SAMBER^^^");
        return src_dobj;
    }

    private int[] p0 = {0x00100010};
}
