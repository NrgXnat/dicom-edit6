/*
 * DicomEdit: DicomObjectI
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.dicomObject;

import org.nrg.dicom.dicomedit.Tag;
import org.nrg.dicom.dicomedit.TagPath;
import org.nrg.dicom.dicomedit.Value;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Iterator;

/**
 * <p> Interface for manipulating DICOM Objects. </p>
 *
 * <p> These are the methods DicomEdit uses to manipulate DICOM Objects. It provides a facade behind which specific
 * versions of Dicom libraries can be hidden, e.g. dcm4che2. This separation facilitates the migration to other libs. </p>
 *
 * <p> {@link TagPath} is the primary object used to address tags within DICOM objects. {@link TagPath} can
 * contain wild-card characters and/or private-creator IDs so TagPaths don't necessarily address unique elements. It is up to
 * the DicomObject to resolve these references in the context of the a DicomObject's instance. </p>
 *
 * <p> Some methods are overloaded with int or int[] tag parameters and are primarily provided for convenience in initializing
 * and validating unit tests. </p>
 *
 * <p> DicomEdit manipulates all tag values as Strings regardless of the tag's value representation (VR). </p>
 *
 */
public interface DicomObjectI {

    String getString(TagPath tagPath);

    String getString(int tag);

    String getString(int... tag);

    int resolvePrivateTag(int tag, String pvtCreator, boolean create);

    void assign(TagPath tp, String assignedString);

    void assign( int tag, Value value);

    void assign(int[] tags, Value assignedValue);

    void delete( TagPath tagPath);

    void delete(int tag);

    void delete(int[] tags);

    void write(OutputStream os) throws IOException;

    boolean contains( int tag);

    String getPrivateCreator( int tag);

    boolean isSequenceElement(int t);

    Iterator<DicomElementI> iterator();

    boolean isEmpty();

    // static interface methods are supported in 1.8
//    static boolean isPrivateDataElement(int tag) {
//        return (tag & 0x00010000) != 0;
//    }

    // static interface methods are allowed in 1.8
//    static boolean isPrivateCreatorDataElement(int tag) {
//        return (tag & 0x00010000) != 0 && (tag & 0x0000ff00) == 0;
//    }

    boolean contains( Tag tag);

    boolean contains( TagPath tagPath);

    DicomObjectI getDicomObject( Tag tag);

    DicomElementI get( Tag tag);

    void deleteAllPrivateTags();

    void deleteEmptyPrivateBlocks();

    /**
     * poke a hole for DicomEdit v4.
     *
     * @return Dcm4che2 instance of a Dicom Object.
     */
    org.dcm4che2.data.DicomObject getDcm4che2Object();
}
