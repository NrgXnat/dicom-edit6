package edu.wustl.mir.nrg;

import edu.wustl.mir.nrg.dicomObject.DicomObjectI;
import edu.wustl.mir.nrg.dicomObject.dcm4che2.DicomObject;

/**
 * Created by drm on 5/25/16.
 */
public abstract class Tag {

    public static final char VERBATIM_MODE_CHAR = '\"';
    public static final char ITEMNUMBER_WILDCARD_CHAR = '%';
    public static final char ITEMNUMBER_DELIMITER_START_CHAR = '[';
    public static final char ITEMNUMBER_DELIMITER_END_CHAR = ']';
    public static final char SEQUENCE_TAG_SEPARATOR = '/';

    public abstract String getGroup();

    public abstract String getElement();

    public abstract String asString();

    /**
     * Return the integer value of this tag.
     *
     *  Careful! Private tags only resolve to a unique integer in the context of a particular dicom object. This
     *  returns private tags in the first block, "10ee" and may not be the appropriate mapping in a particular context.
     *
     * Throws NumberFormatException if this tag has wild cards and does not map to a unique integer.
     * Use "isSingular()" first to test this.
     *
     * @return
     */
    public abstract int asInt();

    /**
     * Return true if this tag does not contain wildcards and thus maps to a unique integer.
     *
     * @return
     */
    public abstract boolean isSingular();

    public boolean hasWildCard(String s) {
        boolean b = false;
        char[] chars = s.toCharArray();
        for( char c: chars) {
            switch (c) {
                case ITEMNUMBER_WILDCARD_CHAR:
                    b = true;
                    break;
                default:
                    b = false;
            }
        }
        return b;
    }

    public String padLeft( String s, int minWidth, char padChar) {
        if( s.length() >= minWidth) {
            return s;
        }
        else {
            int padSize = minWidth - s.length();
            StringBuilder sb = new StringBuilder( minWidth);
            for( int i = 0; i < padSize; i++) sb.append( padChar);
            sb.append(s);
            return sb.toString();
        }
    }

    public static Tag createTag(int t, DicomObjectI parentDicomObject) {
        Tag tag;
        if (DicomObjectI.isPrivateDataElement(t)) {
            String pvtCreatorID;
            if (DicomObjectI.isPrivateCreatorDataElement(t)) {
                pvtCreatorID = parentDicomObject.getString(t);
//                tag = new TagPrivate( t, pvtCreatorID);
                tag = new TagPrivateCreator(t, pvtCreatorID);
            } else {
                pvtCreatorID = parentDicomObject.getPrivateCreator(t);
                tag = new TagPrivate(t, pvtCreatorID);
            }
        } else {
            tag = new TagPublic(t);
        }

        // TODO:  worried about the assummption of itemnumber here.
        if( parentDicomObject.isSequenceElement( t)) {
            tag = new TagSequence( tag, 0);
        }

        return tag;
    }

}
