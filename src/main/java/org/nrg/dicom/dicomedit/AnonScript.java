package org.nrg.dicom.dicomedit;

import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Set;

/**
 * Created by davidmaffitt on 4/24/17.
 */
public interface AnonScript {
    String getVersionString();

    InputStream getInputStream() throws UnsupportedEncodingException;

    String asString();

    Set<Integer> getReferencedTags();

    Set<String> getVariableNames() ;

    Set<String> getExternalVariableNames() ;
}
