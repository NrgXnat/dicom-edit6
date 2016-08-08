package edu.wustl.mir.nrg;

import edu.wustl.mir.nrg.dicomObject.dcm4che2.DicomObject;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static junit.framework.TestCase.*;

/**
 * Created by drm on 8/8/16.
 */
public class TestAssignmentStatemnt {
    public static String ASSIGN_TO_VARIABLE_FROM_PUBLIC_TAG = "foo := (0010,0010)";

    @Test
    public void testAssignToVariable() throws IOException {
        final DicomObject src_dobj = new DicomObject();

        int[] s = {0x00100010};
        src_dobj.putString( s, "Patient^Name");

        assertTrue(src_dobj.contains(0x00100010));
        assertEquals( src_dobj.getString(s), "Patient^Name");

        final ScriptApplicator sa = new ScriptApplicator(bytes(ASSIGN_TO_VARIABLE_FROM_PUBLIC_TAG));

        assertNull( sa.getVariable("foo"));

        final DicomObject result_dobj = sa.apply(src_dobj);

        assertEquals( sa.getVariable("foo").asString(), "Patient^Name");
    }


    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

}
