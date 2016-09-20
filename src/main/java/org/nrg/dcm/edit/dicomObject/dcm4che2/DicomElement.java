/*
 * DicomEdit: org.nrg.dcm.edit.dicomObject.dcm4che2.DicomElement
 * XNAT http://www.xnat.org
 * Copyright (c) 2016, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit.dicomObject.dcm4che2;

import org.nrg.dcm.edit.dicomObject.DicomElementI;
import org.nrg.dcm.edit.dicomObject.DicomObjectI;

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
        return new DicomObject( element.getDicomObject( i));
    }

    @Override
    public void removeItem( int i) {
        element.removeDicomObject(i);
    }
}
