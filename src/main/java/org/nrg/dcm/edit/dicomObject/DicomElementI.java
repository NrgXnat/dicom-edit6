package org.nrg.dcm.edit.dicomObject;

/**
 * Interface representing elements within DICOM Ojbects.
 *
 * Essential for dealing with sequence elements. This interface provides a boundary between DicomEdit and underlying
 * DICOM libraries, e.g. dcm4che2.
 *
 */
public interface DicomElementI {

    int tag();

    boolean hasItems();

    int countItems();

    DicomObjectI getDicomObject( int i);

    void removeItem( int i);
}
