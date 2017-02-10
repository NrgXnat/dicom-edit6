/*
 * DicomEdit: org.nrg.dcm.edit.Tag
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dcm.edit;

import org.nrg.dcm.edit.dicomObject.DicomObjectI;

/**
 * Created by drm on 5/25/16.
 */
public abstract class Tag {

    public static final char VERBATIM_MODE_CHAR = '\"';
    public static final char ITEMNUMBER_WILDCARD_CHAR = '%';
    public static final char ITEMNUMBER_DELIMITER_START_CHAR = '[';
    public static final char ITEMNUMBER_DELIMITER_END_CHAR = ']';
    public static final char SEQUENCE_TAG_SEPARATOR = '/';
    public static final char HEX_DIGIT_WILDCARD_CHAR1 = 'X';
    public static final char HEX_DIGIT_WILDCARD_CHAR2 = 'x';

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

    /**
     * Return true if wild card char is detected in string.
     *
     * TODO: let the parser do this work.
     *
     * @param s String containing the group or element portion of a tag.
     * @return true if the component contains a wild card char.
     */
    public boolean hasWildCard(String s) {
        boolean b = false;
        char[] chars = s.toCharArray();
        for( char c: chars) {
            switch (c) {
                case ITEMNUMBER_WILDCARD_CHAR:
                case HEX_DIGIT_WILDCARD_CHAR1:
                case HEX_DIGIT_WILDCARD_CHAR2:
                    b = true;
                    break;
                default:
                    b = false;
            }
        }
        return b;
    }

    public static String padLeft( String s, int minWidth, char padChar) {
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

}
