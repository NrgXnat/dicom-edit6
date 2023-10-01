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
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationException;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationRuntimeException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.assertEquals;

import static org.nrg.dicom.dicomedit.TestUtils.TestTag;
import static org.nrg.dicom.dicomedit.TestUtils.put;

/**
 * Run tests of shiftDateByIncrement function.
 *
 */
public class TestShiftDateByIncrementFunction {

    /**
     * Test date shift in simple tags.
     *
     * @throws MizerException
     */
    @Test
    public void testSimpleTags() throws MizerException {

        String script =
                "(0008,0020) := shiftDateByIncrement[ (0008,0020), \"14\"]\n" +
                        "(0008,0021) := shiftDateByIncrement[ (0008,0021), \"14\"]";

        final DicomObjectI src_dobj = createTestObject();

        assertEquals( "PatientName", src_dobj.getString(patientName));

        assertEquals( "20120919", src_dobj.getString(studyDate));
        assertEquals( "20131231", src_dobj.getString(seriesDate));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        final DicomObjectI result_dobj = sa.apply(src_dobj);

        assertEquals( "PatientName", src_dobj.getString(patientName));

        assertEquals( "20121003", result_dobj.getString(studyDate));
        assertEquals( "20140114", result_dobj.getString(seriesDate));
    }

    @Test
    public void test5YearShiftTags() throws MizerException {
        // Note date changes because of leap year.
        // 5 * 365 = 1825
        String script =
                "(0008,0020) := shiftDateByIncrement[ (0008,0020), \"1825\"]\n" ;

        final DicomObjectI src_dobj = createTestObject();

        assertEquals( "PatientName", src_dobj.getString(patientName));

        assertEquals( "20120919", src_dobj.getString(studyDate));
        assertEquals( "20131231", src_dobj.getString(seriesDate));

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        final DicomObjectI result_dobj = sa.apply(src_dobj);

        assertEquals( "PatientName", src_dobj.getString(patientName));

        assertEquals( "20170918", result_dobj.getString(studyDate));
    }

    @Test
    public void testShiftString() throws MizerException {
        DicomObjectI dobj = createTestObject();

        TestTag t1 = new TestTag( 0x0008002A, "19600519", "19610514");
        TestTag t2 = new TestTag( 0x00189516, "20200101120000.000000", "20200101120010.000000");
        TestTag t3 = new TestTag( 0x00189517, "20200101120000.800000", "20200101120010.800000");
        TestTag t4 = new TestTag( 0x00189804, "20200228235800", "20200229000100");
        TestTag t5 = new TestTag( 0x00189919, "19960808140000", "19960808135000");

        put(dobj, t1);
        put(dobj, t2);
        put(dobj, t3);
        put(dobj, t4);
        put(dobj, t5);

        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        assertEquals( t2.initialValue, dobj.getString(t2.tag));
        assertEquals( t3.initialValue, dobj.getString(t3.tag));
        assertEquals( t4.initialValue, dobj.getString(t4.tag));
        assertEquals( t5.initialValue, dobj.getString(t5.tag));

        String script =
                "(0008,002A) := shiftDateByIncrement[ (0008,002A), \"360\"]\n" +
                        "(0018,9516) := shiftDateTimeByIncrement[\"20200101120000.000000\", \"10\"]\n" +
                        "(0018,9517) := shiftDateTimeByIncrement[\"20200101120000.800000\", \"10\"]\n" +
                        "(0018,9804) := shiftDateTimeByIncrement[\"20200228235800\", \"180\"]\n" +
                        "(0018,9919) := shiftDateTimeByIncrement[\"19960808140000\", \"-600\"]\n" ;

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj);

        assertEquals( t1.postValue, dobj.getString(t1.tag));
        assertEquals( t2.postValue, dobj.getString(t2.tag));
        assertEquals( t3.postValue, dobj.getString(t3.tag));
        assertEquals( t4.postValue, dobj.getString(t4.tag));
        assertEquals( t5.postValue, dobj.getString(t5.tag));
    }

    @Test(expected = ScriptEvaluationRuntimeException.class)
    public void testNotADateString() throws MizerException {
        DicomObjectI dobj = createTestObject();

        TestTag t1 = new TestTag( 0x0008002A, "date");

        put(dobj, t1);

        assertEquals( t1.initialValue, dobj.getString(t1.tag));

        String script =
                "(0008,002A) := shiftDateByIncrement[ (0008,002A), \"360\"]\n" ;

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj);

        assertEquals( t1.postValue, dobj.getString(t1.tag));
    }

    @Test(expected = ScriptEvaluationRuntimeException.class)
    public void testMissingDateString() throws MizerException {
        DicomObjectI dobj = createTestObject();

        TestTag t1 = new TestTag( 0x0008002A, "date");

        String script =
                "(0008,002A) := shiftDateByIncrement[ (0008,002A), \"360\"]\n" ;

        final RestrictedScriptApplicator sa = new BaseScriptApplicator( bytes(script));
        dobj = sa.apply(dobj);

    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

    private DicomObjectI createTestObject() {
        final DicomObjectI src_dobj = DicomObjectFactory.newInstance();

        src_dobj.putString(patientName, "PatientName");

        src_dobj.putString(studyDate, "20120919");
        src_dobj.putString(seriesDate, "20131231");

        return src_dobj;
    }

    private static int[] patientName = {0x00100010};

    private static int[] studyDate = {0x00080020};
    private static int[] seriesDate = {0x00080021};

}
