package edu.wustl.mir.nrg.dicomObject;

/**
 * Created by drm on 8/1/16.
 */
public interface DicomElementI {

    int tag();

    boolean hasItems();

    int countItems();

    DicomObjectI getDicomObject( int i);

    void removeItem( int i);
}
