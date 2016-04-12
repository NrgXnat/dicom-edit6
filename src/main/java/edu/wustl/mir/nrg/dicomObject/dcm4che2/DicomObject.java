package edu.wustl.mir.nrg.dicomObject.dcm4che2;

import edu.wustl.mir.nrg.Value;
import edu.wustl.mir.nrg.dicomObject.DicomObjectI;
import org.dcm4che2.io.DicomInputStream;

import java.io.IOException;
import java.io.InputStream;

/**
 * This version of DicomObjectI delegates to DicomObject dcm4che2.
 *
 * Created by drm on 4/11/16.
 */
public class DicomObject implements DicomObjectI {

    private org.dcm4che2.data.DicomObject dobj;

    public DicomObject( InputStream is) throws IOException {
        DicomInputStream dis = new DicomInputStream(is);
        dobj = dis.readDicomObject();
    }

    @Override
    public void assign(String tag, Value value) {

    }

    @Override
    public String getString(int tag) {
        return dobj.getString( tag);
    }
}
