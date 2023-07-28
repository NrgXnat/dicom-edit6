package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;
import static org.nrg.dicom.dicomedit.TestUtils.*;

public class TestFunctionsInConditional {

    @Test
    public void testMatches1() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if (format[\"foo\"] = \"foo\" ) { (0010,0010) := \"if\"}\n" +
                "else { (0010,0010) := \"else\" }";

        TestTag t1 = new TestTag( 0x00100010, "PatientName", "if");

        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1.postValue, dobj.getString( t1.tag));
    }

    @Test
    public void testNotMatches1() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if (format[\"foo\"] = \"bar\" ) { (0010,0010) := \"if\"}\n" +
                "else { (0010,0010) := \"else\" }";

        TestTag t1 = new TestTag( 0x00100010, "PatientName", "else");

        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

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
        dobj = sa.apply( dobj);

        assertEquals( t1.postValue, dobj.getString( t1.tag));
    }

    @Test
    public void testNotMatches2() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if ( \"bar\" = format[\"foo\"] ) { (0010,0010) := \"if\"}\n" +
                "else { (0010,0010) := \"else\" }";

        TestTag t1 = new TestTag( 0x00100010, "PatientName", "else");

        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1.postValue, dobj.getString( t1.tag));
    }
    @Test
    public void testBooleanFunctionTrue() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if (true[] ) { (0010,0010) := \"if\"}\n" +
                "else { (0010,0010) := \"else\" }";

        TestTag t1 = new TestTag( 0x00100010, "PatientName", "if");

        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1.postValue, dobj.getString( t1.tag));
    }

    @Test
    public void testBooleanFunctionFalse() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if (false[] ) { (0010,0010) := \"if\"}\n" +
                "else { (0010,0010) := \"else\" }";

        TestTag t1 = new TestTag( 0x00100010, "PatientName", "else");

        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1.postValue, dobj.getString( t1.tag));
    }

    /**
     * Function returning VOID value tests as false.
     *
     * @throws MizerException
     */
    @Test
    public void testVoidFunction() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        String script = "if (void[] ) { (0010,0010) := \"if\"}\n" +
                "else { (0010,0010) := \"else\" }";

        TestTag t1 = new TestTag( 0x00100010, "PatientName", "else");

        put( dobj, t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1.postValue, dobj.getString( t1.tag));
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
