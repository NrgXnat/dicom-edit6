package edu.wustl.mir.nrg.dicomObject.dcm4che2;

import edu.wustl.mir.nrg.dicomObject.DicomElementI;
import edu.wustl.mir.nrg.dicomObject.DicomObjectI;

/**
 * Created by drm on 8/1/16.
 */
public class DicomElement implements DicomElementI {

    private org.dcm4che2.data.DicomElement element;

    public DicomElement(org.dcm4che2.data.DicomElement element) {
        this.element = element;
    }

    @Override
    public int tag() {
        return element.tag();
    }

    @Override
    public boolean hasItems() {
        return element.hasItems();
    }

    @Override
    public int countItems() {
        return element.countItems();
    }

    @Override
    public DicomObjectI getDicomObject(int i) {
        return new edu.wustl.mir.nrg.dicomObject.dcm4che2.DicomObject( element.getDicomObject( i));
    }

    @Override
    public void removeItem( int i) {
        element.removeDicomObject(i);
    }
}
