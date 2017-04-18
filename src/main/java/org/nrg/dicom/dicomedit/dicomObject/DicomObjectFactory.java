package org.nrg.dicom.dicomedit.dicomObject;

import org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * Instantiate concrete implementations of DicomObjectI.
 *
 *
 */
public class DicomObjectFactory {

    public static DicomObjectI newInstance( File file) throws IOException {
        return new DicomObject( file);
    }

    public static DicomObjectI newInstance( InputStream is) throws IOException {
        return new DicomObject( is);
    }

    /**
     * Create DicomObjectI from the provided dcm4che2 dicom object.
     *
     * This causes the dcm4ch4 lib to leak, but hey, backwards compatability.
     * This is for backwards compatibility with anonymize package.
     *
     * @param matchFile   TODO:  What is this? Ignored for now.
     * @param dicomObject The DICOM object to be processed.
     *
     * @throws IOException When an error occurs during an I/O operation.
     */
    public static DicomObjectI newInstance(File matchFile, org.dcm4che2.data.DicomObject dicomObject) throws IOException {
        return new DicomObject( dicomObject);
    }

    public static DicomObjectI newInstance( org.dcm4che2.data.DicomObject dicomObject) throws IOException {
        return new DicomObject( dicomObject);
    }


}
