package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.nrg.dicom.dicomedit.TestUtils.*;

public class TestTagExists {
    @Test
    public void testSimpleMatch() throws MizerException {
        String script = "(0010,0010) ~ \".*\" ? (0008,103E) := \"exists\" : (0008,103E) := \"absent\"";

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag patientNameTag = new TestTag( 0x00100010, "PatientName");
        TestTag seriesDescriptionTag = new TestTag( 0x0008103E, "", "exists");

        put( dobj, patientNameTag);

        assertEquals( patientNameTag.initialValue, dobj.getString( patientNameTag.tag));
        assertFalse( dobj.contains(seriesDescriptionTag.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertEquals( seriesDescriptionTag.postValue, dobj.getString(seriesDescriptionTag.tag));
    }

    @Test
    public void testMatchEmpty() throws MizerException {
        String script = "(0010,0010) ~ \".*\" ? (0008,103E) := \"exists\" : (0008,103E) := \"absent\"";

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag patientNameTag = new TestTag( 0x00100010, "");
        TestTag seriesDescriptionTag = new TestTag( 0x0008103E, "", "exists");

        put( dobj, patientNameTag);

        assertEquals( patientNameTag.initialValue, dobj.getString( patientNameTag.tag));
        assertFalse( dobj.contains(seriesDescriptionTag.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertEquals( seriesDescriptionTag.postValue, dobj.getString(seriesDescriptionTag.tag));
    }

    @Test
    public void testAbsent() throws MizerException {
        String script = "(0010,0010) ~ \".*\" ? (0008,103E) := \"exists\" : (0008,103E) := \"absent\"";

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag patientNameTag = new TestTag( 0x00100010, "");
        TestTag seriesDescriptionTag = new TestTag( 0x0008103E, "", "absent");

        assertFalse( dobj.contains(patientNameTag.tag));
        assertFalse( dobj.contains(seriesDescriptionTag.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertEquals( seriesDescriptionTag.postValue, dobj.getString(seriesDescriptionTag.tag));
    }

    @Test
    public void testIfExists() throws MizerException {
        String script = "(0010,0010) ~ \".*\" ? hasPatientName := \"true\" : hasPatientName := \"false\"\n" +
                "if (hasPatientName = \"true\" ) { (0008,103E) := \"satisfaction\"}\n" +
                "else { (0008,103E) := \"no satisfaction\" }";
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag patientNameTag = new TestTag( 0x00100010, "");
        TestTag seriesDescriptionTag = new TestTag( 0x0008103E, "", "satisfaction");

        put( dobj, patientNameTag);

        assertTrue( dobj.contains(patientNameTag.tag));
        assertFalse( dobj.contains(seriesDescriptionTag.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertEquals( seriesDescriptionTag.postValue, dobj.getString(seriesDescriptionTag.tag));
    }

    @Test
    public void testIfExistsShort() throws MizerException {
        String script = "if ((0010,0010) ~ \".*\" ) { (0008,103E) := \"satisfaction\"}\n" +
                "else { (0008,103E) := \"no satisfaction\" }";
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag patientNameTag = new TestTag( 0x00100010, "");
        TestTag seriesDescriptionTag = new TestTag( 0x0008103E, "", "satisfaction");

        put( dobj, patientNameTag);

        assertTrue( dobj.contains(patientNameTag.tag));
        assertFalse( dobj.contains(seriesDescriptionTag.tag));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes( script));
        dobj = sa.apply(dobj);

        assertEquals( seriesDescriptionTag.postValue, dobj.getString(seriesDescriptionTag.tag));
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
