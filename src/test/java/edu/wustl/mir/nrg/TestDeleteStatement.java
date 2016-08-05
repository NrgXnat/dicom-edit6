package edu.wustl.mir.nrg;

import edu.wustl.mir.nrg.dicomObject.dcm4che2.DicomObject;
import org.junit.Ignore;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.File;

import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertTrue;

/**
 * Run tests on Delete statements
 *
 * Attempts to create adequate coverage of the following features:
 *
 * 1. Public and Private Tags
 * 2. Sequences of Public and Private Tags nested to arbitrary levels.
 * 3. Singular Tag Paths. i.e. paths that map to a single element
 * 4. Plural Tag Paths.  i.e. paths with wildcards that map to multiple elements
 *
 * Created by drm on 8/2/16.
 */
public class TestDeleteStatement {

    private static final File f1 = new File(TestDeleteStatement.class.getClassLoader().getResource( "dicom/seq/000.dcm").getPath());
    private static final File f2 = new File(TestDeleteStatement.class.getClassLoader().getResource( "dicom/seq/111.dcm").getPath());

    private static final String S_DELETE = "-(0010,0020)\n";
    private static final String S_DELETE_PVT = "-(0013,[CTP]10)\n";
    private static final String S_DELETE_ENTIRE_SEQ = "-(0012,0064)\n";
    private static final String S_DELETE_SEQ_ITEM = "-(0012,0064)[0]\n";
    private static final String S_DELETE_ELEMENT_IN_SEQ_ITEM = "-(0012,0064)[1]/(0008,0104)\n";
    private static final String S_DELETE_ELEMENT_EVERYWHERE = "- * / (0010, 0010)\n";

    @Test
    public void testDeleteSingleTag() throws Exception {
        final DicomObject src_dobj = new DicomObject(f1);
        assertTrue(src_dobj.contains(0x00100020));
        final ScriptApplicator s_delete = new ScriptApplicator(bytes(S_DELETE));
        final DicomObject result_dobj = s_delete.apply(src_dobj);
        assertFalse(result_dobj.contains(0x00100020));
    }

    @Test
    public void testDeleteSinglePvtTag() throws Exception {
        final DicomObject src_dobj = new DicomObject(f1);
        assertTrue(src_dobj.contains(0x00131010));
        final ScriptApplicator s_delete = new ScriptApplicator(bytes(S_DELETE_PVT));
        final DicomObject result_dobj = s_delete.apply(src_dobj);
        assertFalse(result_dobj.contains(0x00131110));
    }

    @Test
    public void testDeleteSeqAtRoot() throws Exception {
        final DicomObject src_dobj = new DicomObject(f1);
        System.out.println( src_dobj);
        assertTrue(src_dobj.contains(0x00120064));
        final ScriptApplicator sa = new ScriptApplicator(bytes(S_DELETE_ENTIRE_SEQ));
        final DicomObject result_dobj = sa.apply(src_dobj);
        assertFalse(result_dobj.contains(0x00120064));
        System.out.println( result_dobj);
    }

    @Test
    @Ignore
    public void testDeleteSeqItem() throws Exception {
        final DicomObject src_dobj = new DicomObject(f1);
        System.out.println( src_dobj);
        assertTrue(src_dobj.contains(0x00120064));
        final ScriptApplicator sa = new ScriptApplicator(bytes(S_DELETE_SEQ_ITEM));
        final DicomObject result_dobj = sa.apply(src_dobj);
        assertFalse(result_dobj.contains(0x00120064));
        System.out.println( result_dobj);
    }

    @Test
    public void testDeleteSeqItemElement() throws Exception {
        final DicomObject src_dobj = new DicomObject(f1);
        System.out.println(src_dobj);
        int[] s = {0x00120064};
        assertTrue( src_dobj.contains(s));
        int[] s00 = {0x00120064,0,0x00080100};
        assertTrue( src_dobj.contains(s00));
        int[] s01 = {0x00120064,0,0x00080102};
        assertTrue( src_dobj.contains(s01));
        int[] s02 = {0x00120064,0,0x00080103};
        assertTrue( src_dobj.contains(s02));
        int[] s03 = {0x00120064,0,0x00080104};
        assertTrue( src_dobj.contains(s03));
        int[] s10 = {0x00120064,1,0x00080100};
        assertTrue( src_dobj.contains(s10));
        int[] s11 = {0x00120064,1,0x00080102};
        assertTrue( src_dobj.contains(s11));
        int[] s12 = {0x00120064,1,0x00080103};
        assertTrue( src_dobj.contains(s12));
        int[] s13 = {0x00120064,1,0x00080104};
        assertTrue( src_dobj.contains(s13));

        final ScriptApplicator sa = new ScriptApplicator(bytes(S_DELETE_ELEMENT_IN_SEQ_ITEM));
        final DicomObject result_dobj = sa.apply(src_dobj);

        assertTrue( result_dobj.contains(s));
        assertTrue( result_dobj.contains(s00));
        assertTrue( result_dobj.contains(s01));
        assertTrue( result_dobj.contains(s02));
        assertTrue( result_dobj.contains(s03));
        assertTrue( result_dobj.contains(s10));
        assertTrue( result_dobj.contains(s11));
        assertTrue( result_dobj.contains(s12));
        assertFalse( result_dobj.contains(s13));
        System.out.println(result_dobj);
    }

    @Test
    public void testDeleteElementEverywhere() throws Exception {
        final DicomObject src_dobj = new DicomObject(f2);
        System.out.println(src_dobj);
        int[] s = {0x00120064};
        assertTrue( src_dobj.contains(s));
        int[] s00 = {0x00120064,0,0x00080100};
        assertTrue( src_dobj.contains(s00));
        int[] s01 = {0x00120064,0,0x00080102};
        assertTrue( src_dobj.contains(s01));
        int[] s02 = {0x00120064,0,0x00080103};
        assertTrue( src_dobj.contains(s02));
        int[] s03 = {0x00120064,0,0x00080104};
        assertTrue( src_dobj.contains(s03));
        int[] s10 = {0x00120064,1,0x00080100};
        assertTrue( src_dobj.contains(s10));
        int[] s11 = {0x00120064,1,0x00080102};
        assertTrue( src_dobj.contains(s11));
        int[] s12 = {0x00120064,1,0x00080103};
        assertTrue( src_dobj.contains(s12));
        int[] s13 = {0x00120064,1,0x00080104};
        assertTrue( src_dobj.contains(s13));

        final ScriptApplicator sa = new ScriptApplicator(bytes(S_DELETE_ELEMENT_EVERYWHERE));
        final DicomObject result_dobj = sa.apply(src_dobj);

        assertTrue( result_dobj.contains(s));
        assertTrue( result_dobj.contains(s00));
        assertTrue( result_dobj.contains(s01));
        assertTrue( result_dobj.contains(s02));
        assertTrue( result_dobj.contains(s03));
        assertTrue( result_dobj.contains(s10));
        assertTrue( result_dobj.contains(s11));
        assertTrue( result_dobj.contains(s12));
        assertFalse( result_dobj.contains(s13));
        System.out.println(result_dobj);
    }

    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
