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
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;
import static org.nrg.dicom.dicomedit.TestUtils.put;

/**
 * Run tests using variables.
 *
 */
public class TestVariables {

    @Test
    public void testDefinedVariable() throws MizerException {

        String script =
                "myVariable := \"myVariableValue\"\n" +
                        "(0010,0010) := myVariable";

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        assertFalse( dobj.contains( 0x00100010));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( "myVariableValue", dobj.getString( 0x000100010));

    }

    @Test
    public void testUndefinedVariable() {
        try {
            String script = "(0010,0010) := myVariable\n";

            DicomObjectI dobj = DicomObjectFactory.newInstance();

            assertFalse( dobj.contains( 0x00100010));

            final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
            dobj = sa.apply( dobj);

            fail("Parse error expected.");
        }
        catch( Exception e) {
            assertTrue( e.getMessage().contains("Unknown variable"));
        }
    }

    @Test
    public void testDefinedVariable2() {
        try {
            String newValue = "newValue";

            String script =
                    "if ( \"foo\" = (0010,0010)) {\n" +
                            "   var := \"" + newValue + "\"\n" +
                            "}\n" +
                            "(0008,1030) := var";

            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag t1 = new TestTag( 0x00100010, "foo");
            TestTag t2 = new TestTag( 0x00081030, "oldValue");
            put( dobj, t1);
            put( dobj, t2);

            assertEquals( t1.value, dobj.getString( t1.tag));
            assertEquals( t2.value, dobj.getString( t2.tag));

            final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
            dobj = sa.apply( dobj);

            assertEquals( newValue, dobj.getString( t2.tag));
        }
        catch( Exception e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void testUndefinedVariable2() {
        try {
            String newValue = "newValue";

            String script =
                    "if ( \"bar\" = (0010,0010)) {\n" +
                            "   var := \"" + newValue + "\"\n" +
                            "}\n" +
                            "(0008,1030) := var";

            DicomObjectI dobj = DicomObjectFactory.newInstance();
            TestTag t1 = new TestTag( 0x00100010, "foo");
            TestTag t2 = new TestTag( 0x00081030, "oldValue");
            put( dobj, t1);
            put( dobj, t2);

            assertEquals( t1.value, dobj.getString( t1.tag));
            assertEquals( t2.value, dobj.getString( t2.tag));

            final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
            dobj = sa.apply( dobj);

            fail("Parse error expected.");
        }
        catch( Exception e) {
            assertTrue( e.getMessage().contains("Unknown variable"));
        }
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
