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
import org.nrg.dicom.dicomedit.TestUtils.TestTag;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.exceptions.ScriptEvaluationRuntimeException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.nrg.dicom.dicomedit.TestUtils.bytes;
import static org.nrg.dicom.dicomedit.TestUtils.put;

/**
 * Run tests of scriptProcessorRemoveEndLineComments.
 *
 */
public class TestRemoveEndLineComments {

    @Test
    public void test() throws MizerException {
        ScriptProcessorRemoveEndLineComments processor = new ScriptProcessorRemoveEndLineComments();

        String line0 = "foo";
        String line0_post = line0;
        String line1 = "foo // comment.";
        String line1_post = "foo ";
        String line2 = "// comment.";
        String line2_post = "";
        String line3 = "// comment. // comment";
        String line3_post = "";
        String line4 = "";
        String line4_post = "";
        String line5 = "foo[(0019,{fubar}XX)/*]";
        String line5_post = line5;
        String line6 = "foo//\"snafu\"";
        String line6_post = "foo";
        String line7 = "https://foo.com/bar/nuts";
        String line7_post = line7;
        String line8 = "https://foo.com/bar/nuts//comment";
        String line8_post = "https://foo.com/bar/nuts";
        String line9 = "//https://foo.com/bar/nuts//comment";
        String line9_post = "";
        String line10 = "(0010,1000) := getURL[\"https://run.mocky.io/v3/bf4da7a0-09c5-4d68-9bec-6ed5d8229930\"]";
        String line10_post = line10;

        List<String> lines = Arrays.asList(line0, line1, line2, line3, line4, line5, line6, line7, line8, line9, line10);

        assertEquals(line0, lines.get(0));
        assertEquals(line1, lines.get(1));
        assertEquals(line2, lines.get(2));
        assertEquals(line3, lines.get(3));
        assertEquals(line4, lines.get(4));
        assertEquals(line5, lines.get(5));
        assertEquals(line6, lines.get(6));
        assertEquals(line7, lines.get(7));
        assertEquals(line8, lines.get(8));
        assertEquals(line9, lines.get(9));
        assertEquals(line10, lines.get(10));

        List<String> lines_post = processor.process(lines);

        assertEquals(line0_post, lines_post.get(0));
        assertEquals(line1_post, lines_post.get(1));
        assertEquals(line2_post, lines_post.get(2));
        assertEquals(line3_post, lines_post.get(3));
        assertEquals(line4_post, lines_post.get(4));
        assertEquals(line5_post, lines_post.get(5));
        assertEquals(line6_post, lines_post.get(6));
        assertEquals(line7_post, lines_post.get(7));
        assertEquals(line8_post, lines_post.get(8));
        assertEquals(line9_post, lines_post.get(9));
        assertEquals(line10_post, lines_post.get(10));

    }

}
