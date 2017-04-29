package org.nrg.dicom.dicomedit;

import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Set;

/**
 * The model for a generic anon script.
 *
 */
public interface AnonScript {

    /**
     * Anon scripts are versioned.
     *
     * @return Return a string representing the version of this script.
     */
    String getVersionString();

    /**
     * Return an inputStream to the sciipt's contents.
     *
     * @return an inputStream to the contents of the script.
     * @throws UnsupportedEncodingException
     */
    InputStream getInputStream() throws UnsupportedEncodingException;

    /**
     * Return the script as a string.
     *
     * @return the script as a string.
     */
    String asString();

    /**
     * Return the set of all DICOM tags referenced in this script.
     *
     * @return the set of all DICOM tags referenced in this script.
     */
    Set<Integer> getReferencedTags();

    /**
     * Return the set of all variables referenced in the script.
     *
     * @return the set of all referenced variables
     */
    Set<String> getVariableNames() ;

    /**
     * Return the set of variables referenced in the script whose value must be set from outside the script.
     * @return the set of variables that must be set externally.
     */
    Set<String> getExternalVariableNames() ;

}
