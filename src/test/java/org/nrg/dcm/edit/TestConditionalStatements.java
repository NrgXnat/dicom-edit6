package org.nrg.dcm.edit;

import org.junit.Test;
import org.nrg.dcm.edit.dicomObject.dcm4che2.DicomObject;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Run tests of assignment/initialization statements.
 *
 * Assignment/Initialization statements have syntax: lvalue := value
 * lvalue is a tagpath or a variable. Tagpaths are singular or plural-valued (have wildcards). Assigning to a
 * plural-valued tagpath is an error.
 * value is one of String, number, tagpath, function or variable. Tagpaths are singular or pluraled valued. Assigning
 * from a plural-valued tagpath is an error.
 *
 * Created by drm on 8/8/16.
 */
public class TestConditionalStatements {

    @Test
    public void testMatchesLiteralRegex() throws IOException {
        final DicomObject src_dobj = new DicomObject();

        String statement = "(0008,0080) ~ \"Some Institution\" : (0008,0080) := \"New Institute\" \n";
        int[] s = {0x00080080};
        src_dobj.putString( s, "Some Institution");

        assertTrue(src_dobj.contains(0x00080080));
        assertEquals( src_dobj.getString(s), "Some Institution");

        final ScriptApplicator sa = new ScriptApplicator(bytes(statement));
        final DicomObject result_dobj = sa.apply(src_dobj);

        assertEquals( result_dobj.getString(0x00080080), "New Institute");
    }

    @Test
    public void testNotMatchesLiteralRegex() throws IOException {
        final DicomObject src_dobj = new DicomObject();

        String statement = "(0008,0080) !~ \"Some Institution\" : (0008,0080) := \"New Institute\" \n";
        int[] s = {0x00080080};
        src_dobj.putString( s, "Some FooFoo Institution");

        assertTrue(src_dobj.contains(0x00080080));
        assertEquals( src_dobj.getString(s), "Some FooFoo Institution");

        final ScriptApplicator sa = new ScriptApplicator(bytes(statement));
        final DicomObject result_dobj = sa.apply(src_dobj);

        assertEquals( result_dobj.getString(0x00080080), "New Institute");
    }

    @Test
    public void testDigitClassRegex() throws IOException {
        final DicomObject src_dobj = new DicomObject();

        String statement = "(0008,0020) ~ \"20[0-9]{6}\" : (0010,4000) := \"Session 20XX\" \n";
        int[] s = {0x00080020};
        src_dobj.putString( s, "20061214");

        assertTrue(src_dobj.contains(0x00080020));
        assertEquals( src_dobj.getString(s), "20061214");

        final ScriptApplicator sa = new ScriptApplicator(bytes(statement));
        final DicomObject result_dobj = sa.apply(src_dobj);

        assertEquals( result_dobj.getString(0x00104000), "Session 20XX");
    }

    @Test
    public void testDigitPredefinedClassRegex() throws IOException {
        final DicomObject src_dobj = new DicomObject();

        // double escape the 'd' char because here, the regex is a string in a string.
        // this results in a DE processing the statement: (0008,0020)~"20\\d{6}":(0010,4000):="Session 20XX"
        String statement = "(0008,0020) ~ \"20\\\\d\\\\d\\\\d\\\\d\\\\d\\\\d\" : (0010,4000) := \"Session 20XX\" \n";
        int[] s = {0x00080020};
        src_dobj.putString( s, "20061214");

        assertTrue(src_dobj.contains(0x00080020));
        assertEquals( src_dobj.getString(s), "20061214");

        final ScriptApplicator sa = new ScriptApplicator(bytes(statement));
        final DicomObject result_dobj = sa.apply(src_dobj);

        assertEquals( result_dobj.getString(0x00104000), "Session 20XX");
    }


    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

//    public static void main(String[] args) {
//
//        String s = "20061214";
//        String regex = "20[0-9]{6}";
//
//        boolean isMatch = s.matches(regex);
//        System.out.println( "\nString " + s + " matches " + regex + "?  " + isMatch);
//
//        regex = "20\\d{6}";
//        isMatch = s.matches(regex);
//
//        System.out.println( "\nString " + s + " matches " + regex + "?  " + isMatch);
//    }
}
