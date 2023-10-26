package org.nrg.dicom.dicomedit;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.test.workers.resources.ResourceManager;

import java.io.File;
import java.io.FileOutputStream;

import static org.junit.Assert.*;
import static org.nrg.dicom.dicomedit.TestUtils.*;

public class TestBlankKnownPHIFunction {

    /**
     * blankKnownPHI also blanks the tags that are the source of the PHI.
     *
     * @throws MizerException
     */
    @Test()
    public void testBlankKnownPHI() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag t0 = new TestTag( 0x00100010, "PatientName","");
        TestTag t1 = new TestTag( 0x00080050, "AccessionNumber","");
        TestTag t2 = new TestTag( 0x00300102, "PatientName", "");
        TestTag t3 = new TestTag( 0x00300103, "AccessionNumber", "");

        put( dobj, t0);
        put( dobj, t1);
        put( dobj, t2);
        put( dobj, t3);

        assertEquals( t0.initialValue, dobj.getString( t0.tag));
        assertEquals( t1.initialValue, dobj.getString( t1.tag));
        assertEquals( t2.initialValue, dobj.getString( t2.tag));
        assertEquals( t3.initialValue, dobj.getString( t3.tag));

        final String script = "blankKnownPHI[(0010,0010), (0008,0050)]\n";

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj);

        assertTrue( StringUtils.isEmpty( dobj.getString( t0.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t1.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t2.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t3.tag)));
    }

    @Test()
    public void testBlankKnownPHIInSequences() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag t0 = new TestTag( 0x00100010, "PatientName","");
        TestTag t1 = new TestTag( 0x00080050, "AccessionNumber","");
        TestTag t2 = new TestTag( 0x00300102, "PatientName", "");
        TestTag t3 = new TestTag( 0x00300103, "AccessionNumber", "");
        TestSeqTag t4_0_t1 = new TestSeqTag( new int[]{0x00420010,0,0x00360001}, "t4_0_t1");
        TestSeqTag t4_0_t2 = new TestSeqTag( new int[]{0x00420010,0,0x00360002}, "AccessionNumber", "");
        TestSeqTag t4_1_t1 = new TestSeqTag( new int[]{0x00420010,1,0x00360001}, "t4_1_t1");
        TestSeqTag t4_1_t2 = new TestSeqTag( new int[]{0x00420010,1,0x00360002}, "PatientName", "");

        put( dobj, t0);
        put( dobj, t1);
        put( dobj, t2);
        put( dobj, t3);
        put( dobj, t4_0_t1);
        put( dobj, t4_0_t2);
        put( dobj, t4_1_t1);
        put( dobj, t4_1_t2);

        assertEquals( t0.initialValue, dobj.getString( t0.tag));
        assertEquals( t1.initialValue, dobj.getString( t1.tag));
        assertEquals( t2.initialValue, dobj.getString( t2.tag));
        assertEquals( t3.initialValue, dobj.getString( t3.tag));
        assertEquals( t4_0_t1.initialValue, dobj.getString( t4_0_t1.tag));
        assertEquals( t4_0_t2.initialValue, dobj.getString( t4_0_t2.tag));
        assertEquals( t4_1_t1.initialValue, dobj.getString( t4_1_t1.tag));
        assertEquals( t4_1_t2.initialValue, dobj.getString( t4_1_t2.tag));

        final String script = "blankKnownPHI[(0010,0010), (0008,0050)]\n";

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj);

        assertTrue( StringUtils.isEmpty( dobj.getString( t0.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t1.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t2.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t3.tag)));
        assertEquals( t4_0_t1.postValue, dobj.getString( t4_0_t1.tag));
        assertTrue( StringUtils.isEmpty( dobj.getString( t4_0_t2.tag)));
        assertEquals( t4_1_t1.postValue, dobj.getString( t4_1_t1.tag));
        assertTrue( StringUtils.isEmpty( dobj.getString( t4_1_t2.tag)));
    }

    @Test()
    public void testWildcard() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag t0 = new TestTag( 0x00100010, "PatientName","");
        TestTag t1 = new TestTag( 0x00080050, "AccessionNumber","");
        TestTag t2 = new TestTag( 0x00089201, "PatientName", "");
        TestTag t3 = new TestTag( 0x00089203, "AccessionNumber", "");

        put( dobj, t0);
        put( dobj, t1);
        put( dobj, t2);
        put( dobj, t3);

        assertEquals( t0.initialValue, dobj.getString( t0.tag));
        assertEquals( t1.initialValue, dobj.getString( t1.tag));
        assertEquals( t2.initialValue, dobj.getString( t2.tag));
        assertEquals( t3.initialValue, dobj.getString( t3.tag));

        final String script = "blankKnownPHI[(0008,920X)]\n";

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj);

        assertTrue( StringUtils.isEmpty( dobj.getString( t0.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t1.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t2.tag)));
        assertTrue( StringUtils.isEmpty( dobj.getString( t3.tag)));
    }
    @Test()
    public void testVRs() {
        try {
            ClassLoader loader = TestBlankKnownPHIFunction.class.getClassLoader();
//            File file = new File(loader.getResource("dicom/IM_0001").toURI());
//            DicomObjectI dobj = DicomObjectFactory.newInstance(file);
            DicomObjectI dobj = DicomObjectFactory.newInstance();

            TestTag studyDate = new TestTag(0x00080020, "20100430", "");
            TestTag seriesDate = new TestTag(0x00080021, "20100430", "");
            // missing?
//            TestTag t2 = new TestTag(0x00181204, "PatientName", "");
            TestTag patientsWeight = new TestTag(0x00101030, "10", "");
            TestTag instanceNumber = new TestTag(0x00200013, "1", "");
            TestTag samplesPerPixel = new TestTag(0x00280002, "1", "");
            TestTag datapointRows = new TestTag(0x00289001, "1", "");
            TestTag p1 = new TestTag(0x20011013, "1", "");
            TestTag p2 = new TestTag(0x20011014, "1", "");
            TestTag p3 = new TestTag(0x20011015, "1", "");
            TestTag p4 = new TestTag(0x20011018, "3", "");
            TestTag p5 = new TestTag(0x2001101d, "1", "");
            TestSeqTag p6_1 = new TestSeqTag(new int[]{0x2001105f,0,0x2001102d},"3");
            TestSeqTag p6_2 = new TestSeqTag(new int[]{0x2001105f,0,0x20011035},"1");
            TestTag p7 = new TestTag(0x20011088, "1", "");

            put(dobj, studyDate);
            put(dobj, seriesDate);
//            put(dobj, t2);
            put(dobj, patientsWeight);
            put(dobj, instanceNumber);
            put(dobj, samplesPerPixel);
            put(dobj, datapointRows);
            put(dobj, p1);
            put(dobj, p2);
            put(dobj, p3);
            put(dobj, p4);
            put(dobj, p5);
            put(dobj, p6_1);
            put(dobj, p6_2);
            put(dobj, p7);

            assertEquals(studyDate.initialValue, dobj.getString(studyDate.tag));
            assertEquals(seriesDate.initialValue, dobj.getString(seriesDate.tag));
//            assertEquals(t2.initialValue, dobj.getString(t2.tag));
            assertEquals(patientsWeight.initialValue, dobj.getString(patientsWeight.tag));
            assertEquals(instanceNumber.initialValue, dobj.getString(instanceNumber.tag));
            assertEquals(samplesPerPixel.initialValue, dobj.getString(samplesPerPixel.tag));
            assertEquals(datapointRows.initialValue, dobj.getString(datapointRows.tag));
            assertEquals(p1.initialValue, dobj.getString(p1.tag));
            assertEquals(p2.initialValue, dobj.getString(p2.tag));
            assertEquals(p3.initialValue, dobj.getString(p3.tag));
            assertEquals(p4.initialValue, dobj.getString(p4.tag));
            assertEquals(p5.initialValue, dobj.getString(p5.tag));
            assertEquals(p6_1.initialValue, dobj.getString(p6_1.tag));
            assertEquals(p6_2.initialValue, dobj.getString(p6_2.tag));
            assertEquals(p7.initialValue, dobj.getString(p7.tag));

            final String script = "blankKnownPHI[(0020,0013), (0008,0020)]\n";

            dobj.write(new FileOutputStream("/tmp/vr.dcm"));
            final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
            dobj = sa.apply(dobj);

        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testVariableArgWithString() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag t0 = new TestTag( 0x00189020, "SomeValue","");

        put( dobj, t0);

        assertEquals( t0.initialValue, dobj.getString( t0.tag));

        final String script = "tag_to_remove := \"(0018,9020)\"\n" +
                "blankKnownPHI[tag_to_remove]";

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj);

        assertTrue( StringUtils.isEmpty( dobj.getString( t0.tag)));
    }

    @Test
    public void testStringArg() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag t0 = new TestTag( 0x00189020, "SomeValue","");

        put( dobj, t0);

        assertEquals( t0.initialValue, dobj.getString( t0.tag));

        final String script = "tag_to_remove := blankKnownPHI[\"(0018,9020)\"]";

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj);

        assertTrue( StringUtils.isEmpty( dobj.getString( t0.tag)));
    }
    private static final ResourceManager _resourceManager = ResourceManager.getInstance();
    private static final File watermelon = _resourceManager.getTestResourceFile("dicom/IM_0001");

    @Test
    public void testWatermelon() {
        try {
            DicomObjectI dobj = DicomObjectFactory.newInstance(watermelon);

            final RestrictedScriptApplicator sa = new BaseScriptApplicator(resourceFileInputStream("scripts/lists.das"));
            dobj = sa.apply(dobj);

            assertTrue( true);

        } catch( Exception e) {
            e.printStackTrace();
            fail( "Unexpected exception: " + e);
        }
    }
}
