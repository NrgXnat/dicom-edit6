package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class MissingPrivateBlockIDDoctorTest {

    /**
     * public tags
     * private tags
     * public seq with public and private tags
     * public seq with private seq with public tags
     * private seq with public tags
     * private seq with private tags
     */

    /**
     * No missing creator-id tags.
     */
    @Test
    public void testNoOp() {
        // public tags
        TestTag t1 = new TestTag(  0x00100010, "t1");
        // private tags with creator id.
        TestTag pc1 = new TestTag( 0x00190010, "pc1 id");
        TestTag pc1_1 = new TestTag( 0x00191001, "pc1_1");
        TestTag pc1_2 = new TestTag( 0x00191002, "pc1_2");
        // public seq with public tags and private tags with private creator
        TestSeqTag s1_0_1 = new TestSeqTag( new int[] {0x00120064,0,0x00080100}, "s1 item0 1");
        TestSeqTag s1_0_2 = new TestSeqTag( new int[] {0x00120064,0,0x00080101}, "s1 item0 2");
        TestSeqTag s1_0_pc1 = new TestSeqTag( new int[] {0x00120064,0,0x00290010}, "s1_0_pc1");
        TestSeqTag s1_0_pc1_1 = new TestSeqTag( new int[] {0x00120064,0,0x00291001}, "s1_0_pc1_1");
        TestSeqTag s1_0_pc1_2 = new TestSeqTag( new int[] {0x00120064,0,0x00291002}, "s1_0_pc1_2");
        // public seq with private seq with public  tags
        TestSeqTag s2_0_pc1 = new TestSeqTag( new int[] {0x00160002,0,0x00390010}, "s2_0_pc1");
        TestSeqTag s2_0_pc1_s1_0_t1 = new TestSeqTag( new int[] {0x00160002,0,0x00391001,0,00100010}, "s2_0_pc1_s1_0_t1");
        TestSeqTag s2_0_pc1_s1_0_t2 = new TestSeqTag( new int[] {0x00160002,0,0x00391001,0,00100020}, "s2_0_pc1_s1_0_t2");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( t1.tag, t1.value);
        dobj.putString( pc1.tag, pc1.value);
        dobj.putString( pc1_1.tag, pc1_1.value);
        dobj.putString( pc1_2.tag, pc1_2.value);
        dobj.putString( s1_0_1.tag, s1_0_1.value);
        dobj.putString( s1_0_2.tag, s1_0_2.value);
        dobj.putString( s1_0_pc1.tag, s1_0_pc1.value);
        dobj.putString( s1_0_pc1_1.tag, s1_0_pc1_1.value);
        dobj.putString( s1_0_pc1_2.tag, s1_0_pc1_2.value);
        dobj.putString( s2_0_pc1.tag, s2_0_pc1.value);
        dobj.putString( s2_0_pc1_s1_0_t1.tag, s2_0_pc1_s1_0_t1.value);
        dobj.putString( s2_0_pc1_s1_0_t2.tag, s2_0_pc1_s1_0_t2.value);

        assertEquals( t1.value, t1.valueFrom( dobj));
        assertEquals( pc1.value, pc1.valueFrom( dobj));
        assertEquals( pc1_1.value, pc1_1.valueFrom( dobj));
        assertEquals( pc1_2.value, pc1_2.valueFrom( dobj));
        assertEquals( s1_0_1.value, s1_0_1.valueFrom( dobj));
        assertEquals( s1_0_2.value, s1_0_2.valueFrom( dobj));
        assertEquals( s1_0_pc1.value, s1_0_pc1.valueFrom( dobj));
        assertEquals( s1_0_pc1_1.value, s1_0_pc1_1.valueFrom( dobj));
        assertEquals( s1_0_pc1_2.value, s1_0_pc1_2.valueFrom( dobj));
        assertEquals( s2_0_pc1.value, s2_0_pc1.valueFrom( dobj));
        assertEquals( s2_0_pc1_s1_0_t1.value, s2_0_pc1_s1_0_t1.valueFrom( dobj));
        assertEquals( s2_0_pc1_s1_0_t2.value, s2_0_pc1_s1_0_t2.valueFrom( dobj));

        MissingPrivateBlockIDDoctor visitor = new MissingPrivateBlockIDDoctor( new MissingPrivateCreatorIDPrognosticator());
        visitor.visit( dobj);

        assertEquals( t1.value, t1.valueFrom( dobj));
        assertEquals( pc1.value, pc1.valueFrom( dobj));
        assertEquals( pc1_1.value, pc1_1.valueFrom( dobj));
        assertEquals( pc1_2.value, pc1_2.valueFrom( dobj));
        assertEquals( s1_0_1.value, s1_0_1.valueFrom( dobj));
        assertEquals( s1_0_2.value, s1_0_2.valueFrom( dobj));
        assertEquals( s1_0_pc1.value, s1_0_pc1.valueFrom( dobj));
        assertEquals( s1_0_pc1_1.value, s1_0_pc1_1.valueFrom( dobj));
        assertEquals( s1_0_pc1_2.value, s1_0_pc1_2.valueFrom( dobj));
        assertEquals( s2_0_pc1.value, s2_0_pc1.valueFrom( dobj));
        assertEquals( s2_0_pc1_s1_0_t1.value, s2_0_pc1_s1_0_t1.valueFrom( dobj));
        assertEquals( s2_0_pc1_s1_0_t2.value, s2_0_pc1_s1_0_t2.valueFrom( dobj));
    }

    /**
     * Missing top-level private-creator id.  No way to guess value.
     */
    @Test
    public void testMissingTag() {
        // public tags
        TestTag t1 = new TestTag(  0x00100010, "t1");
        // private tags with creator id.
        TestTag pc1 = new TestTag( 0x00190010, "pc1 id");
        TestTag pc1_1 = new TestTag( 0x00191001, "pc1_1");
        TestTag pc1_2 = new TestTag( 0x00191002, "pc1_2");
        // private tags without creator id.
        // the missing pvt creator tag:
        TestTag pc2 = new TestTag( 0x00190011, "pc2 id");
        TestTag pc2_1 = new TestTag( 0x00191101, "pc2_1");
        TestTag pc2_2 = new TestTag( 0x00191102, "pc2_2");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( t1.tag, t1.value);
        dobj.putString( pc1.tag, pc1.value);
        dobj.putString( pc1_1.tag, pc1_1.value);
        dobj.putString( pc1_2.tag, pc1_2.value);
        dobj.putString( pc2_1.tag, pc2_1.value);
        dobj.putString( pc2_2.tag, pc2_2.value);

        assertEquals( t1.value, t1.valueFrom( dobj));
        assertEquals( pc1.value, pc1.valueFrom( dobj));
        assertEquals( pc1_1.value, pc1_1.valueFrom( dobj));
        assertEquals( pc1_2.value, pc1_2.valueFrom( dobj));
        assertFalse( dobj.contains( pc2.tag));
        assertEquals( pc2_1.value, pc2_1.valueFrom( dobj));
        assertEquals( pc2_2.value, pc2_2.valueFrom( dobj));

        MissingPrivateBlockIDDoctor visitor = new MissingPrivateBlockIDDoctor( new MissingPrivateCreatorIDPrognosticator());
        visitor.visit( dobj);

        assertEquals( t1.value, t1.valueFrom( dobj));
        assertEquals( pc1.value, pc1.valueFrom( dobj));
        assertEquals( pc1_1.value, pc1_1.valueFrom( dobj));
        assertEquals( pc1_2.value, pc1_2.valueFrom( dobj));
        // can't guess creator id and insert it.
        assertFalse( dobj.contains( pc2.tag));
        assertEquals( pc2_1.value, pc2_1.valueFrom( dobj));
        assertEquals( pc2_2.value, pc2_2.valueFrom( dobj));
    }

    /**
     * Enclosing sequence is public. No way to guess private creator id.
     */
    @Test
    public void testMissingTag2() {
        // public seq
        //            with public tags
        TestSeqTag s1_0_1 = new TestSeqTag( new int[] {0x00120064,0,0x00080100}, "s1 item0 1");
        TestSeqTag s1_0_2 = new TestSeqTag( new int[] {0x00120064,0,0x00080101}, "s1 item0 2");

        //            and private tags with private creator
        TestSeqTag s1_0_pc1 = new TestSeqTag( new int[] {0x00120064,0,0x00290010}, "s1_0_pc1");
        TestSeqTag s1_0_pc1_1 = new TestSeqTag( new int[] {0x00120064,0,0x00291001}, "s1_0_pc1_1");
        TestSeqTag s1_0_pc1_2 = new TestSeqTag( new int[] {0x00120064,0,0x00291002}, "s1_0_pc1_2");

        //            and private tags without private creator. No guess.
        TestSeqTag s1_0_pc2 = new TestSeqTag( new int[] {0x00120064,0,0x00290011}, "s1_0_pc2");
        TestSeqTag s1_0_pc2_1 = new TestSeqTag( new int[] {0x00120064,0,0x00291101}, "s1_0_pc2_1");
        TestSeqTag s1_0_pc2_2 = new TestSeqTag( new int[] {0x00120064,0,0x00291102}, "s1_0_pc2_2");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( s1_0_1.tag, s1_0_1.value);
        dobj.putString( s1_0_2.tag, s1_0_2.value);
        dobj.putString( s1_0_pc1.tag, s1_0_pc1.value);
        dobj.putString( s1_0_pc1_1.tag, s1_0_pc1_1.value);
        dobj.putString( s1_0_pc1_2.tag, s1_0_pc1_2.value);
        // The missing pvt creator id.
        // dobj.putString( s1_0_pc2.tag, s1_0_pc2.value);
        dobj.putString( s1_0_pc2_1.tag, s1_0_pc2_1.value);
        dobj.putString( s1_0_pc2_2.tag, s1_0_pc2_2.value);

        assertEquals( s1_0_1.value, dobj.getString( s1_0_1.tag));
        assertEquals( s1_0_2.value, dobj.getString( s1_0_2.tag));
        assertEquals( s1_0_pc1.value, dobj.getString( s1_0_pc1.tag));
        assertEquals( s1_0_pc1_1.value, dobj.getString( s1_0_pc1_1.tag));
        assertEquals( s1_0_pc1_2.value, dobj.getString( s1_0_pc1_2.tag));
        assertFalse( dobj.contains( s1_0_pc2.tag));
        assertEquals( s1_0_pc2_1.value, dobj.getString( s1_0_pc2_1.tag));
        assertEquals( s1_0_pc2_2.value, dobj.getString( s1_0_pc2_2.tag));

        MissingPrivateBlockIDDoctor visitor = new MissingPrivateBlockIDDoctor( new MissingPrivateCreatorIDPrognosticator());
        visitor.visit( dobj);

        assertEquals( s1_0_1.value, dobj.getString( s1_0_1.tag));
        assertEquals( s1_0_2.value, dobj.getString( s1_0_2.tag));
        assertEquals( s1_0_pc1.value, dobj.getString( s1_0_pc1.tag));
        assertEquals( s1_0_pc1_1.value, dobj.getString( s1_0_pc1_1.tag));
        assertEquals( s1_0_pc1_2.value, dobj.getString( s1_0_pc1_2.tag));
        // Not inserted.
        assertFalse( dobj.contains( s1_0_pc2.tag));
        assertEquals( s1_0_pc2_1.value, dobj.getString( s1_0_pc2_1.tag));
        assertEquals( s1_0_pc2_2.value, dobj.getString( s1_0_pc2_2.tag));
    }

    /**
     * Enclosing sequence is private. Use its creator id.
     */
    @Test
    public void testMissingTag3() {
        // private seq with creator id
        //            with public tags
        TestTag p1 = new TestTag( 0x00370012, "p1-c");
        TestSeqTag s1_0_1 = new TestSeqTag( new int[] {0x00371200,0,0x00080100}, "s1 item0 1");
        TestSeqTag s1_0_2 = new TestSeqTag( new int[] {0x00371200,0,0x00080101}, "s1 item0 2");

        //            and private tags with private creator
        TestSeqTag s1_0_pc1 = new TestSeqTag( new int[] {0x00371200,0,0x00290010}, "s1_0_pc1");
        TestSeqTag s1_0_pc1_1 = new TestSeqTag( new int[] {0x00371200,0,0x00291001}, "s1_0_pc1_1");
        TestSeqTag s1_0_pc1_2 = new TestSeqTag( new int[] {0x00371200,0,0x00291002}, "s1_0_pc1_2");

        //            and private tags without private creator. Guess p1-c.
        TestSeqTag s1_0_pc2 = new TestSeqTag( new int[] {0x00371200,0,0x00290011}, "s1_0_pc2");
        TestSeqTag s1_0_pc2_1 = new TestSeqTag( new int[] {0x00371200,0,0x00291101}, "s1_0_pc2_1");
        TestSeqTag s1_0_pc2_2 = new TestSeqTag( new int[] {0x00371200,0,0x00291102}, "s1_0_pc2_2");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( p1.tag, p1.value);
        dobj.putString( s1_0_2.tag, s1_0_2.value);
        dobj.putString( s1_0_pc1.tag, s1_0_pc1.value);
        dobj.putString( s1_0_pc1_1.tag, s1_0_pc1_1.value);
        dobj.putString( s1_0_pc1_2.tag, s1_0_pc1_2.value);
        // Missing creator id
        // dobj.putString( s1_0_pc2.tag, s1_0_pc2.value);
        dobj.putString( s1_0_pc2_1.tag, s1_0_pc2_1.value);
        dobj.putString( s1_0_pc2_2.tag, s1_0_pc2_2.value);

        assertEquals( p1.value, dobj.getString( p1.tag));
        assertEquals( s1_0_2.value, dobj.getString( s1_0_2.tag));
        assertEquals( s1_0_pc1.value, dobj.getString( s1_0_pc1.tag));
        assertEquals( s1_0_pc1_1.value, dobj.getString( s1_0_pc1_1.tag));
        assertEquals( s1_0_pc1_2.value, dobj.getString( s1_0_pc1_2.tag));
        assertFalse( dobj.contains( s1_0_pc2.tag));
        assertEquals( s1_0_pc2_1.value, dobj.getString( s1_0_pc2_1.tag));
        assertEquals( s1_0_pc2_2.value, dobj.getString( s1_0_pc2_2.tag));

        MissingPrivateBlockIDDoctor visitor = new MissingPrivateBlockIDDoctor( new MissingPrivateCreatorIDPrognosticator());
        visitor.visit( dobj);

        assertEquals( p1.value, dobj.getString( p1.tag));
        assertEquals( s1_0_2.value, dobj.getString( s1_0_2.tag));
        assertEquals( s1_0_pc1.value, dobj.getString( s1_0_pc1.tag));
        assertEquals( s1_0_pc1_1.value, dobj.getString( s1_0_pc1_1.tag));
        assertEquals( s1_0_pc1_2.value, dobj.getString( s1_0_pc1_2.tag));
        // inserted private creator id with parent tag's creator id.
        assertEquals( p1.value, dobj.getString( s1_0_pc2.tag));
        assertEquals( s1_0_pc2_1.value, dobj.getString( s1_0_pc2_1.tag));
        assertEquals( s1_0_pc2_2.value, dobj.getString( s1_0_pc2_2.tag));
    }

    /**
     * Emageon data
     *
     * {0x00090012} = "EMAGEON JPEG2K INFO"
     *
     * {0x00091200,0,0x00232013};
     * {0x00091200,0,0x00232015};
     * {0x00091200,0,0x00232015,0,0x00232016};
     * {0x00091200,0,0x00232015,0,0x00232017};
     * {0x00091200,0,0x00232015,0,0x00232018};
     * {0x00091200,0,0x00232015,0,0x00232019};
     *
     * Missing pvt creator ids:
     * {0x00091200,0,0x00230020};
     * {0x00091200,0,0x00232015,0,0x00230020};
     *
     * Create them with enclosing {0x00090012} = "EMAGEON JPEG2K INFO"
     */
    @Test
    public void testDE_61() {
        TestTag p1c = new TestTag( 0x00090012, "EMAGEON JPEG2K INFO");

        // Missing creator id for sequence item
        TestSeqTag p1_ps1c = new TestSeqTag( new int[] {0x00091200,0,0x00230020}, "p1_ps1");
        TestSeqTag p1_ps1_13 = new TestSeqTag( new int[] {0x00091200,0,0x00232013}, "p1_ps1_13");

        // Missing creator id for sequence item.
        TestSeqTag p1_ps1_ps1c = new TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00230020}, "p1_ps1_ps1c");
        TestSeqTag p1_ps1_ps1_16 = new TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00232016}, "p1_ps1_ps1_16");
        TestSeqTag p1_ps1_ps1_17 = new TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00232017}, "p1_ps1_ps1_17");
        TestSeqTag p1_ps1_ps1_18 = new TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00232018}, "p1_ps1_ps1_18");
        TestSeqTag p1_ps1_ps1_19 = new TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00232019}, "p1_ps1_ps1_19");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( p1c.tag, p1c.value);
        // Don't add missing creator id
        // dobj.putString( p1_ps1c.tag, p1_ps1c.value);
        dobj.putString( p1_ps1_13.tag, p1_ps1_13.value);
        // Don't add missing creator id
        // dobj.putString( p1_ps1_ps1c.tag, p1_ps1_ps1c.value);
        dobj.putString( p1_ps1_ps1_16.tag, p1_ps1_ps1_16.value);
        dobj.putString( p1_ps1_ps1_17.tag, p1_ps1_ps1_17.value);
        dobj.putString( p1_ps1_ps1_18.tag, p1_ps1_ps1_18.value);
        dobj.putString( p1_ps1_ps1_19.tag, p1_ps1_ps1_19.value);

        assertEquals( p1c.value, dobj.getString( p1c.tag));
        assertFalse( dobj.contains( p1_ps1c.tag));
        assertEquals( p1_ps1_13.value, dobj.getString( p1_ps1_13.tag));
        assertFalse( dobj.contains( p1_ps1_ps1c.tag));
        assertEquals( p1_ps1_ps1_16.value, dobj.getString( p1_ps1_ps1_16.tag));
        assertEquals( p1_ps1_ps1_17.value, dobj.getString( p1_ps1_ps1_17.tag));
        assertEquals( p1_ps1_ps1_18.value, dobj.getString( p1_ps1_ps1_18.tag));
        assertEquals( p1_ps1_ps1_19.value, dobj.getString( p1_ps1_ps1_19.tag));

        MissingPrivateBlockIDDoctor visitor = new MissingPrivateBlockIDDoctor( new MissingPrivateCreatorIDPrognosticator());
        visitor.visit( dobj);

        assertEquals( p1c.value, dobj.getString( p1c.tag));
        assertEquals( p1c.value, dobj.getString( p1_ps1c.tag));
        assertEquals( p1_ps1_13.value, dobj.getString( p1_ps1_13.tag));
        assertEquals( p1c.value, dobj.getString( p1_ps1_ps1c.tag));
        assertEquals( p1_ps1_ps1_16.value, dobj.getString( p1_ps1_ps1_16.tag));
        assertEquals( p1_ps1_ps1_17.value, dobj.getString( p1_ps1_ps1_17.tag));
        assertEquals( p1_ps1_ps1_18.value, dobj.getString( p1_ps1_ps1_18.tag));
        assertEquals( p1_ps1_ps1_19.value, dobj.getString( p1_ps1_ps1_19.tag));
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