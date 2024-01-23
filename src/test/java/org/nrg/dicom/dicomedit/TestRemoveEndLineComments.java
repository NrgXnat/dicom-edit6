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

        List<String> lines = Arrays.asList(line0, line1, line2, line3, line4, line5, line6);

        assertEquals(line0, lines.get(0));
        assertEquals(line1, lines.get(1));
        assertEquals(line2, lines.get(2));
        assertEquals(line3, lines.get(3));
        assertEquals(line4, lines.get(4));
        assertEquals(line5, lines.get(5));
        assertEquals(line6, lines.get(6));

        List<String> lines_post = processor.process(lines);

        assertEquals(line0_post, lines_post.get(0));
        assertEquals(line1_post, lines_post.get(1));
        assertEquals(line2_post, lines_post.get(2));
        assertEquals(line3_post, lines_post.get(3));
        assertEquals(line4_post, lines_post.get(4));
        assertEquals(line5_post, lines_post.get(5));
        assertEquals(line6_post, lines_post.get(6));

    }

}
