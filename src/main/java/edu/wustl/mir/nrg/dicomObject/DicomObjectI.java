package edu.wustl.mir.nrg.dicomObject;

import edu.wustl.mir.nrg.Value;

/**
 * Interface for manipulating the DicomObject.
 *
 * Specific version of DicomObject library can be hidden behind here,
 * e.g. dcm4che2
 *
 * Created by drm on 4/11/16.
 */
public interface DicomObjectI {

    void assign( String tag, Value value);

    String getString(int tag);
}
