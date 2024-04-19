package org.nrg.dicom.dicomedit;

import org.junit.Ignore;
import org.junit.Test;
import org.nrg.dicom.dicomedit.visitor.DicomObjectTagVisitor;
import org.nrg.dicom.dicomedit.visitor.DumpDicomPvtTagVisitor;
import org.nrg.dicom.dicomedit.visitor.DumpDicomTagVisitor;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.test.workers.resources.ResourceManager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;

import static org.junit.Assert.assertTrue;
import static org.nrg.dicom.dicomedit.TestUtils.*;

public class DumpTagVisitorTest {

    @Test
    public void test() {
        TestTag p1 = new TestTag(0x00090012, "p1");
        TestSeqTag s1 = new TestSeqTag(new int[]{0x00091200, 0, 0x00230020}, "s1");
        TestSeqTag s1_s1 = new TestSeqTag(new int[]{0x00091200, 0, 0x000232015, 0, 0x00230020}, "s1_s1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        put(dobj, p1);
        put(dobj, s1);
        put(dobj, s1_s1);

        DumpDicomTagVisitor dumpDicomTagVisitor = new DumpDicomTagVisitor(System.out);
        dumpDicomTagVisitor.visit(dobj);

        assertTrue(true);

    }

    private static final ResourceManager _resourceManager = ResourceManager.getInstance();
    private static final File de11 = _resourceManager.getTestResourceFile("dicom/IM_0001");

    /**
     * Useful tool for dumping a file and seeing tags as int[].
     *
     * @throws MizerException
     * @throws IOException
     */
    @Test
    @Ignore
    public void dumpOne() throws MizerException, IOException {
        final DicomObjectI dobj = DicomObjectFactory.newInstance(de11);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
//        try (PrintStream os = new PrintStream( "/tmp/dumpone.txt")) {
        try (PrintStream os = new PrintStream(baos)) {
            DicomObjectTagVisitor visitor = new DumpDicomPvtTagVisitor(os);
            visitor.visit(dobj);
        }
        baos.toString().split("\\R");
    }
}