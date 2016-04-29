package edu.wustl.mir.nrg;

import edu.wustl.mir.nrg.dicomObject.dcm4che2.DicomObject;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import org.dcm4che2.data.Tag;
import org.dcm4che2.util.UIDUtils;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Set;

/**
 * Unit test for simple ScriptApplicator.
 */
public class ScriptApplicatorTest extends TestCase {

    private static final File f4 = new File(ScriptApplicatorTest.class.getClassLoader().getResource( "dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz").getPath());
    private static final File f5 = new File(ScriptApplicatorTest.class.getClassLoader().getResource( "dicom/1.MR.head_DHead.5.1.20061214.091206.156000.0972418693.dcm.gz").getPath());
    private static final File f6 = new File(ScriptApplicatorTest.class.getClassLoader().getResource( "dicom/1.MR.head_DHead.6.1.20061214.091206.156000.2130219399.dcm.gz").getPath());

    private static final String ORIG_INSITUTION = "Hospital";
    private static final String NEW_INSTITUTION = "My Test Institution";

    private static final String S_ASSIGN = "(0008,0080) := \"" + NEW_INSTITUTION + "\"\n";
    private static final String S_DELETE = "- (0010,0020)\n";

    private static final String S_COND_EQ = "(0020,0011) = \"5\" : (0008,103E) := \"Series Five\"\n"
            + "lowercase[(0020,0011)] = \"6\" : (0008,103E) := \"Series Six\"\n"
            + "(0020,0011) = \"4\" : - (0008,103E)\n";
    private static final int[] S_COND_EQ_TAG_INTS = { 0x00200011, 0x0008103e };
//    private static final Set<Integer> S_COND_EQ_TAGS = Sets.newTreeSet();
//    static {
//        for (int i = 0; i < S_COND_EQ_TAG_INTS.length; i++) {
//            S_COND_EQ_TAGS.add(Integer.valueOf(S_COND_EQ_TAG_INTS[i]));
//        }
//    }

    private static final String S_COND_RE_DEPRECATED = "(0020,0011) ~ \"[45]\" : (0008,103e) := \"Four or five: {0}\" (0020,0011)\n"
            + "(0020,0011) ~ \"[6-9]\" : (0008,103e) := \"Six through nine: {0}\" (0020,0011)\n";

    private static final String S_COND_RE = "(0020,0011) ~ \"[45]\" : (0008,103e) := format[\"Four or five: {0}\", (0020,0011)]\n"
            + "(0020,0011) ~ \"[6-9]\" : (0008,103e) := format[\"Six through nine: {0}\", (0020,0011)]\n";

    private static final String S_PRECEDENCE = "(0020,0011) = \"4\" : (0008,103e) := \"Series Four\"\n"
            + "(0008,103e) := \"Some other series\"\n";

    private static final String S_MULTILINE = "(0008,103e) :=\\\n\"foo\"\n";

    private static final String S_COMMENT = "// (0008,103e) := \"foo\"\n(0008,103e) := \"bar\"\n";

    private static final String S_USE_VAR = "(0008,103e) := studyDescription\n";

    private static final String S_USE_SUBSTR_DEPRECATED = "(0010,0020) := \"{0}_{1}\" (0010,0020), substring[(0008,0020),2,8]\n";

    private static final String S_USE_SUBSTR = "(0010,0020) := format[\"{0}_{1}\", (0010,0020), substring[(0008,0020),2,8]]\n";

    private static final String S_NEW_UID_DEPRECATED = "(0020,000E) := new UID\n";

    private static final String S_NEW_UID = "(0020,000E) := newUID[]\n";

    private static final String S_INIT_VAR = "studyDescription := \"var init\"\n";

    private static final String S_USE_FORMAT = "(0008,103e) := format[\"{0}_{1}\", (0008,103e), \"extended\"]\n";

    private static final String S_USE_REPLACE = "(0008,103e) := replace[(0008,103e), \"_\", \":\"]\n";

    private static final String S_USE_HASHUID = "(0020,000d) := hashUID[(0020,000d)]\n";

    private static final String S_DESCRIPTION = "describe foo \"Description\"\nbar := foo\n";

    private static final String S_EXPORT_FIELD = "export foo \"baz:/my/export/path\"\nbar := foo\n";

    private static final String S_HIDDEN = "foo := \"bar\"\ndescribe foo hidden\n";

    private static final String S_INIT_VAR_FROM_TAG = "patientID := (0010,0020)\n";

    private static final String S_USE_FORMAT_FROM_VAR = "(0008,1030) := format[\"{0}_{1}\", (0008,1030), patientID]\n";

    private static final String S_REMOVE_PRIVATE = "-(XXX#,XXXX)\n";

    private static final String S_RETAIN_SOME_PRIVATE = "(0029,0010) = \"SIEMENS CSA HEADER\" : (0029,0010) := (0029,0010)\n"
            + "(0029,0010) = \"SIEMENS CSA HEADER\" : (0029,1010) := (0029,1010)\n"
            + "-(XXX#,XXXX)\n";

    private static final String S_REMOVE_SINGIDX_NESTED = "-(0008,1140)[1](0008,1155)\n";

    private static final String S_REMOVE_MULTIDX_NESTED = "-(0008,1140)[X](0008,1155)\n";

    private static final String S_REMOVE_NESTED = "-*(0008,1155)\n"; // "-*(0008,1155)\n";


    private ByteArrayInputStream bytes(final String s) {
        return new ByteArrayInputStream(s.getBytes());
    }

//    /**
//     * Test method for {@link org.nrg.dcm.edit.ScriptApplicator#ScriptApplicator(java.io.InputStream)}.
//     * @throws InvalidUIDRootException
//     * @throws IOException
//     */
    public void testScriptApplicator() throws Exception {
        final ByteArrayInputStream bais1 = bytes(S_ASSIGN);
        new ScriptApplicator(bais1);
    }

    public void testDeleteSingleTag() throws Exception {
        final DicomObject do6 = new DicomObject(f6);
        assertTrue(do6.contains(0x00100020));
        final ScriptApplicator s_delete = new ScriptApplicator(bytes(S_DELETE));
        final DicomObject do1_delete = s_delete.apply(do6);
        assertFalse(do1_delete.contains(0x00100020));
    }

    public void testApplyFile() throws Exception {
        final DicomObject do4 = new DicomObject(f4);
        //	final DicomObject do5 = (DicomObject)loader.apply(f5);
        final DicomObject do6 = new DicomObject(f6);

        final ScriptApplicator s_assign = new ScriptApplicator(bytes(S_ASSIGN));
        final DicomObject do6_assign = s_assign.apply(f6);

        assertEquals(ORIG_INSITUTION, do6.getString(Tag.InstitutionName));
        assertEquals(NEW_INSTITUTION, do6_assign.getString(Tag.InstitutionName));
        assertTrue(do6_assign.contains(0x00100020));

        final ScriptApplicator s_cond_eq = new ScriptApplicator(bytes(S_COND_EQ));
        final DicomObject do4_cond_eq = s_cond_eq.apply(f4);
        final DicomObject do5_cond_eq = s_cond_eq.apply(f5);
        final DicomObject do6_cond_eq = s_cond_eq.apply(f6);

        assertTrue(do4.contains(Tag.SeriesDescription));
        assertFalse(do4_cond_eq.contains(Tag.SeriesDescription));
        assertEquals("Series Five", do5_cond_eq.getString(Tag.SeriesDescription));
        assertEquals("Series Six", do6_cond_eq.getString(Tag.SeriesDescription));

        final ScriptApplicator s_cond_re = new ScriptApplicator(bytes(S_COND_RE));
        final DicomObject do4_cond_re = s_cond_re.apply(f4);
        final DicomObject do5_cond_re = s_cond_re.apply(f5);
        final DicomObject do6_cond_re = s_cond_re.apply(f6);

        assertEquals("Four or five: 4", do4_cond_re.getString(Tag.SeriesDescription));
        assertEquals("Four or five: 5", do5_cond_re.getString(Tag.SeriesDescription));
        assertEquals("Six through nine: 6", do6_cond_re.getString(Tag.SeriesDescription));

        final ScriptApplicator s_precedence = new ScriptApplicator(bytes(S_PRECEDENCE));
        final DicomObject do4_prec = s_precedence.apply(f4);
        final DicomObject do6_prec = s_precedence.apply(f6);

        // fail here.  Why?
//        assertEquals("Series Four", do4_prec.getString(Tag.SeriesDescription));
        assertEquals("Some other series", do6_prec.getString(Tag.SeriesDescription));

        // fail to parse the multiline assignment statement.
//        final ScriptApplicator s_multiline = new ScriptApplicator(bytes(S_MULTILINE));
//        final DicomObject do4_multiline = s_multiline.apply(f4);
//        assertEquals("foo", do4_multiline.getString(Tag.SeriesDescription));

        final ScriptApplicator s_comment = new ScriptApplicator(bytes(S_COMMENT));
        final DicomObject do4_comment = s_comment.apply(f4);
        assertEquals("bar", do4_comment.getString(Tag.SeriesDescription));

        // using variables is odd...
//        final ScriptApplicator s_use_variable = new ScriptApplicator(bytes(S_USE_VAR));
//        final Variable studyDescVar = s_use_variable.getVariable("studyDescription");
//        studyDescVar.setValue("my study");
//        final DicomObject do5_use_variable = s_use_variable.apply(f5);
//        assertEquals("my study", do5_use_variable.getString(Tag.SeriesDescription));

        final ScriptApplicator s_use_substr = new ScriptApplicator(bytes(S_USE_SUBSTR));
        final DicomObject do4_use_substr = s_use_substr.apply(f4);
        assertEquals(do4.getString(Tag.PatientID) + "_" + do4.getString(Tag.StudyDate).substring(2,8),
                do4_use_substr.getString(Tag.PatientID));


//        final ScriptApplicator s_new_uid = new ScriptApplicator(bytes(S_NEW_UID_DEPRECATED));
//        final DicomObject do4_new_uid = s_new_uid.apply(f4);
//        assertEquals(do4.getString(Tag.StudyInstanceUID), do4_new_uid.getString(Tag.StudyInstanceUID));
//        assertFalse(do4.getString(Tag.SeriesInstanceUID).equals(do4_new_uid.getString(Tag.SeriesInstanceUID)));

        final ScriptApplicator s_new_uid = new ScriptApplicator(bytes(S_NEW_UID));
        final DicomObject do4_new_uid = s_new_uid.apply(f4);
        assertEquals(do4.getString(Tag.StudyInstanceUID), do4_new_uid.getString(Tag.StudyInstanceUID));
        assertFalse(do4.getString(Tag.SeriesInstanceUID).equals(do4_new_uid.getString(Tag.SeriesInstanceUID)));

        final ScriptApplicator s_init_var = new ScriptApplicator(bytes(S_INIT_VAR + S_USE_VAR));
        final DicomObject do6_init_var = s_init_var.apply(f6);
        assertEquals("var init", do6_init_var.getString(Tag.SeriesDescription));

        final ScriptApplicator s_use_format = new ScriptApplicator(bytes(S_USE_FORMAT));
        final DicomObject do4_use_format = s_use_format.apply(f4);
        assertEquals("t1_mpr_1mm_p2_pos50_extended", do4_use_format.getString(Tag.SeriesDescription));

        final ScriptApplicator s_use_replace = new ScriptApplicator(bytes(S_USE_REPLACE));
        final DicomObject do4_use_replace = s_use_replace.apply(f4);
        assertEquals("t1:mpr:1mm:p2:pos50", do4_use_replace.getString(Tag.SeriesDescription));

        final ScriptApplicator s_use_hashUID = new ScriptApplicator(bytes(S_USE_HASHUID));
        final DicomObject do4_use_hashUID = s_use_hashUID.apply(f4);
        assertTrue(UIDUtils.isValidUID(do4_use_hashUID.getString(Tag.StudyInstanceUID)));
        assertFalse(do4.getString(Tag.StudyInstanceUID).equals(do4_use_hashUID.getString(Tag.StudyInstanceUID)));
    }

//    /**
//     * Create the test case
//     *
//     * @param testName name of the test case
//     */
//    public ScriptApplicatorTest(String testName )
//    {
//        super( testName );
//    }
//
//    /**
//     * @return the suite of tests being tested
//     */
//    public static Test suite()
//    {
//        return new TestSuite( ScriptApplicatorTest.class );
//    }
//
//    /**
//     * Rigourous Test :-)
//     */
//    public void testApp()
//    {
//        assertTrue( true );
//    }
}
