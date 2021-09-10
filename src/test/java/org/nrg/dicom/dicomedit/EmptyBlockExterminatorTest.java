package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import static org.junit.Assert.*;

public class EmptyBlockExterminatorTest {

    @Test
    public void test1() {
        TestTag p1 = new TestTag(0x00090012, "p1");
        TestSeqTag s1 = new TestSeqTag( new int[] {0x00091200,0,0x00230020}, "s1");
        TestSeqTag s1_s1 = new TestSeqTag( new int[] {0x00091200,0,0x000232015,0,0x00230020}, "s1_s1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( p1.tag, p1.value);
        dobj.putString( s1.tag, s1.value);
        dobj.putString( s1_s1.tag, s1_s1.value);

        EmptyBlockExterminator exterminator = new EmptyBlockExterminator();
        exterminator.visit( dobj);

        assertTrue( true);
    }

    /**
     *  * (0009,0012) LO #20 [EMAGEON JPEG2K INFO] Private Creator Data Element
     *  * (0009,1200) SQ #-1 [1 item] ?
     *  * >ITEM #1:
     *  * >(0023,0020) LO #20 [EMAGEON JPEG2K INFO] Private Creator Data Element
     *  * >(0023,2015) SQ #-1 [1 item] ?
     *  * >>ITEM #1:
     *  * >>(0023,0020) LO #20 [EMAGEON JPEG2K INFO] Private Creator Data Element
     *
     */
    @Test
    public void test() {
        TestTag p1 = new TestTag(0x00090012, "p1");
        TestSeqTag s1 = new TestSeqTag( new int[] {0x00091200,0,0x00230020}, "s1");
        TestSeqTag s1_s1 = new TestSeqTag( new int[] {0x00091200,0,0x000232015,0,0x00230020}, "s1_s1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( p1.tag, p1.value);
        dobj.putString( s1.tag, s1.value);
        dobj.putString( s1_s1.tag, s1_s1.value);

        EmptyBlockExterminator exterminator = new EmptyBlockExterminator();
        exterminator.visit( dobj);

        assertTrue( true);
    }

    public class TestTag {
        int tag;
        String value;
        public TestTag( int tag, String value) {
            this.tag = tag;
            this.value = value;
        }
        public String valueFrom( DicomObjectI dobj) {
            return dobj.getString( tag);
        }
    }
    public class TestSeqTag {
        int[] tag;
        String value;
        public TestSeqTag( int[] tag, String value) {
            this.tag = tag;
            this.value = value;
        }
        public String valueFrom( DicomObjectI dobj) {
            return dobj.getString( tag);
        }
    }

}