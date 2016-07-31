package edu.wustl.mir.nrg.dicomObject;

import edu.wustl.mir.nrg.TagPath;
import edu.wustl.mir.nrg.Value;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Interface for manipulating the DicomObject.
 *
 * Specific version of DicomObject library can be hidden behind here,
 * e.g. dcm4che2
 *
 * Created by drm on 4/11/16.
 */
public interface DicomObjectI {

    void assign( int tag, Value value);

    void assign( String tag, Value value);

    String getString(int tag);

    String getString(TagPath tagPath);

    int resolvePrivateTag( int tag, String pvtCreator, boolean create);

//    int createPrivateTag(int tag, String pvtCreator);

    void assign(int[] tags, Value assignedValue);

    void delete(int[] tags);

    void delete(int tag);

    void write(OutputStream os) throws IOException;

    boolean contains( int tag);

    List<String> getTagPaths();

    void assign(TagPath tp, String assignedString);
}
