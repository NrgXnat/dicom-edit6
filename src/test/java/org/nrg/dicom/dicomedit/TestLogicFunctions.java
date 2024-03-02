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

import static org.junit.Assert.assertEquals;
import static org.nrg.dicom.dicomedit.TestUtils.*;

/**
 * Run tests of logic functions, functions in conditionals.
 *
 */
public class TestLogicFunctions {

    @Test
    public void testTrue() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if( true[]) { (0010,0010) := \"true\"}";
        TestTag t1 = new TestTag(0x00100010, "false", "true");
        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString(t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();

        assertEquals( t1.postValue, dobj.getString(t1.tag));
    }

    @Test
    public void testFalse() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if( false[]) { (0010,0010) := \"true\"}";
        TestTag t1 = new TestTag(0x00100010, "false", "false");
        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString(t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();

        assertEquals( t1.postValue, dobj.getString(t1.tag));
    }

    @Test
    public void testAnd() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag(0x00100010, "false", "true");
        put( dobj, t1);

        String script = "if( and[true[], true[]]) { (0010,0010) := \"true\"}";
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.postValue, dobj.getString(t1.tag));

        put(dobj, t1);
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        script = "if( and[true[], false[]]) { (0010,0010) := \"true\"}";
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.initialValue, dobj.getString(t1.tag));

        put(dobj, t1);
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        script = "if( and[false[], false[]]) { (0010,0010) := \"true\"}";
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.initialValue, dobj.getString(t1.tag));

        put(dobj, t1);
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        script = "if( and[false[], false[], false[], true[], false[]]) { (0010,0010) := \"true\"}";
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
    }

    @Test
    public void testOr() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag(0x00100010, "false", "true");
        put( dobj, t1);

        String script = "if( or[true[], true[]]) { (0010,0010) := \"true\"}";
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.postValue, dobj.getString(t1.tag));

        put(dobj, t1);
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        script = "if( or[true[], false[]]) { (0010,0010) := \"true\"}";
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.postValue, dobj.getString(t1.tag));

        put(dobj, t1);
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        script = "if( or[false[], false[]]) { (0010,0010) := \"true\"}";
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( "false", dobj.getString(t1.tag));

        put(dobj, t1);
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        script = "if( or[false[], false[], false[], true[], false[]]) { (0010,0010) := \"true\"}";
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.postValue, dobj.getString(t1.tag));
    }

    @Test
    public void testEquals() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag(0x00100010, "false", "true");
        put( dobj, t1);

        String script = "if( equals[\"foo\", \"foo\"]) { (0010,0010) := \"true\"}";
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.postValue, dobj.getString(t1.tag));

        put( dobj, t1);
        script = "if( equals[\"foo\", \"fubar\"]) { (0010,0010) := \"true\"}";
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( "false", dobj.getString(t1.tag));

    }

    @Test
    public void testIsPresent() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag(0x00100010, "false", "true");
        TestTag t2 = new TestTag(0x00100020, "false", "true");
        put( dobj, t1);

        String script = "if( isPresent[(0010,0010)]) { (0010,0010) := \"true\"}";
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( t1.postValue, dobj.getString(t1.tag));

        put( dobj, t1);
        script = "if( isPresent[ (0010,0020)]) { (0010,0010) := \"true\"}";
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( "false", dobj.getString(t1.tag));

        put( dobj, t1);
        put( dobj, t2);
        script = "if( isPresent[ (0010,0020), (0010,0010)]) { (0010,0010) := \"true\"}";
        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj).getDicomObject();
        assertEquals( "true", dobj.getString(t1.tag));
    }

    @Test
    public void testMatches1() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if (format[\"foo\"] = \"foo\" ) { (0010,0010) := \"if\"}\n" +
                "else { (0010,0010) := \"else\" }";

        TestTag t1 = new TestTag( 0x00100010, "PatientName", "if");

        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj).getDicomObject();

        assertEquals( t1.postValue, dobj.getString( t1.tag));
    }

    @Test
    public void testMatches2() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if ( \"foo\" = format[\"foo\"] ) { (0010,0010) := \"if\"}\n" +
                "else { (0010,0010) := \"else\" }";

        TestTag t1 = new TestTag( 0x00100010, "PatientName", "if");

        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj).getDicomObject();

        assertEquals( t1.postValue, dobj.getString( t1.tag));
    }


}
