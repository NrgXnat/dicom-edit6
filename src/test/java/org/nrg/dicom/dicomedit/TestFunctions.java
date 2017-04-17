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
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Run tests of functions.
 *
 */
public class TestFunctions {
    public static final String ASSIGN_TO_PUBLIC_TAG_FROM_GETURL_FUNCTION = "(0008,0080) := getURL[\"http://www.mocky.io/v2/577eb33e100000c217f261ce\"] \n";

    /**
     * Test the getURL function.
     *
     * Charlie has set up a simple rest call at http://www.mocky.io/v2/577eb33e100000c217f261ce
     * that returns "text_from_URL" string.  We'll see how long mocky provides this service...
     *
     * @throws IOException
     */
    @Test
    public void testGetURLFunction() throws IOException {
        final DicomObjectI src_dobj = new DicomObject();

        int[] s = {0x00080080};

        final ScriptApplicator sa = new ScriptApplicator(bytes(ASSIGN_TO_PUBLIC_TAG_FROM_GETURL_FUNCTION));
        final DicomObjectI result_dobj = sa.apply(src_dobj);

        assertEquals( result_dobj.getString(0x00080080), "text_from_URL");
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
