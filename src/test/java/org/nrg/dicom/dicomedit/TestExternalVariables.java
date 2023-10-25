package org.nrg.dicom.dicomedit;

import org.junit.Test;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import static org.junit.Assert.assertEquals;
import static org.nrg.dicom.dicomedit.TestUtils.bytes;
import static org.nrg.dicom.dicomedit.TestUtils.put;

public class TestExternalVariables {

    @Test
    public void test() throws MizerException {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestUtils.TestTag pid = new TestUtils.TestTag(0x00100020, "pid");
        TestUtils.TestTag pname = new TestUtils.TestTag(0x00100010, "pname");

        put(dobj, pid);
        put(dobj, pname);

        assertEquals(pid.initialValue, dobj.getString(pid.tag));
        assertEquals(pname.initialValue, dobj.getString(pname.tag));

        String script = "pname := (0010,0010)\n"
                + "pid := (0010,0020)";

        final RestrictedScriptApplicator sa = new BaseScriptApplicator(bytes(script));
        dobj = sa.apply(dobj);

        assertEquals(pid.postValue, dobj.getString(pid.tag));
        assertEquals(pname.postValue, dobj.getString(pname.tag));

    }
}
