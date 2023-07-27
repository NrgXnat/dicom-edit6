package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.assertEquals;
import static org.nrg.dicom.dicomedit.TestUtils.put;
import static org.nrg.dicom.dicomedit.TestUtils.TestTag;
import static org.nrg.dicom.dicomedit.TestUtils.TestSeqTag;

public class TestHashUIDListFunction {
    @Test
    public void test1() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag( 0x0020000D, "1.2.3.444.555","2.25.151084009948217556417582685022853404996");
        TestTag t2 = new TestTag( 0x0020000E, "1.2.3.444.555");
        TestSeqTag t3_0_t1 = new TestSeqTag(new int[]{0x00420010,0,0x0020000D}, "1.2.3.444.555.0", "2.25.21621800940148076483240768691790573264");
        TestSeqTag t3_0_t2 = new TestSeqTag(new int[]{0x00420010,0,0x0020000E}, "1.2.3.444.556.0");
        TestSeqTag t3_0_t3_0_t1 = new TestSeqTag(new int[]{0x00420010,0,0x00421111,0,0x0020000D}, "1.2.3.444.555.0.0", "2.25.246763911536756469410628959877942162447");
        TestSeqTag t3_0_t3_0_t2 = new TestSeqTag(new int[]{0x00420010,0,0x00421111,0,0x0020000E}, "1.2.3.444.556.0.0","2.25.198653654406668325403458358514032735383");
        TestSeqTag t3_0_t3_1_t1 = new TestSeqTag(new int[]{0x00420010,0,0x00421111,1,0x0020000D}, "1.2.3.444.555.0.1", "2.25.94494675630523809322742234824423095000");
        TestSeqTag t3_0_t3_1_t2 = new TestSeqTag(new int[]{0x00420010,0,0x00421111,1,0x0020000E}, "1.2.3.444.556.0.1","2.25.213666456057713920646985407178089025968");
        TestSeqTag t3_1_t1 = new TestSeqTag(new int[]{0x00420010,1,0x0020000D}, "1.2.3.444.555.1", "2.25.31826092823790271919652939240837527882");
        TestSeqTag t3_1_t2 = new TestSeqTag(new int[]{0x00420010,1,0x0020000E}, "1.2.3.444.556.1");
        TestSeqTag t4_0_t1 = new TestSeqTag(new int[]{0x00421111,0,0x0020000D}, "1.2.3.444.556.4.0","2.25.293257625700872661070396948471210666012");
        TestSeqTag t4_1_t1 = new TestSeqTag(new int[]{0x00421111,1,0x0020000E}, "1.2.3.444.556.4.1", "2.25.181945547936710404564267554687537362369");
        TestSeqTag t4_1_t2_0_t1 = new TestSeqTag(new int[]{0x00421111,1,0x00421111,0,0x0020000E}, "1.2.3.444.556.4.1","2.25.181945547936710404564267554687537362369");

        put( dobj, t1);
        put( dobj, t2);
        put( dobj, t3_0_t1);
        put( dobj, t3_0_t2);
        put( dobj, t3_1_t1);
        put( dobj, t3_1_t2);
        put( dobj, t3_0_t3_0_t1);
        put( dobj, t3_0_t3_0_t2);
        put( dobj, t3_0_t3_1_t1);
        put( dobj, t3_0_t3_1_t2);
        put( dobj, t4_0_t1);
        put( dobj, t4_1_t1);
        put( dobj, t4_1_t2_0_t1);

        assertEquals( t1.initialValue, dobj.getString( t1.tag));
        assertEquals( t2.initialValue, dobj.getString( t2.tag));
        assertEquals( t3_0_t1.initialValue, dobj.getString( t3_0_t1.tag));
        assertEquals( t3_0_t2.initialValue, dobj.getString( t3_0_t2.tag));
        assertEquals( t3_1_t1.initialValue, dobj.getString( t3_1_t1.tag));
        assertEquals( t3_1_t2.initialValue, dobj.getString( t3_1_t2.tag));
        assertEquals( t3_0_t3_0_t1.initialValue, dobj.getString( t3_0_t3_0_t1.tag));
        assertEquals( t3_0_t3_0_t2.initialValue, dobj.getString( t3_0_t3_0_t2.tag));
        assertEquals( t3_0_t3_1_t1.initialValue, dobj.getString( t3_0_t3_1_t1.tag));
        assertEquals( t3_0_t3_1_t2.initialValue, dobj.getString( t3_0_t3_1_t2.tag));
        assertEquals( t4_0_t1.initialValue, dobj.getString( t4_0_t1.tag));
        assertEquals( t4_1_t1.initialValue, dobj.getString( t4_1_t1.tag));
        assertEquals( t4_1_t2_0_t1.initialValue, dobj.getString( t4_1_t2_0_t1.tag));

        String script = "hashUIDList[*/(0020,000D), +/(0042,1111)/(0020,000E)]";
//        String script = "hashUID[\"+/(0042,1111)/(0020,000E)\"]";
        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply( dobj);

        assertEquals( t1.postValue, dobj.getString( t1.tag));
        assertEquals( t2.postValue, dobj.getString( t2.tag));
        assertEquals( t3_0_t1.postValue, dobj.getString( t3_0_t1.tag));
        assertEquals( t3_0_t2.postValue, dobj.getString( t3_0_t2.tag));
        assertEquals( t3_1_t1.postValue, dobj.getString( t3_1_t1.tag));
        assertEquals( t3_1_t2.postValue, dobj.getString( t3_1_t2.tag));
        assertEquals( t3_0_t3_0_t1.postValue, dobj.getString( t3_0_t3_0_t1.tag));
        assertEquals( t3_0_t3_0_t2.postValue, dobj.getString( t3_0_t3_0_t2.tag));
        assertEquals( t3_0_t3_1_t1.postValue, dobj.getString( t3_0_t3_1_t1.tag));
        assertEquals( t3_0_t3_1_t2.postValue, dobj.getString( t3_0_t3_1_t2.tag));
        assertEquals( t4_0_t1.postValue, dobj.getString( t4_0_t1.tag));
        assertEquals( t4_1_t1.postValue, dobj.getString( t4_1_t1.tag));
        assertEquals( t4_1_t2_0_t1.postValue, dobj.getString( t4_1_t2_0_t1.tag));

    }

    public ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
