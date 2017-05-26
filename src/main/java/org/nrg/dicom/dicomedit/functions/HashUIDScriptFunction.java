/*
 * DicomEdit: org.nrg.dicom.dicomedit.functions.HashUIDFunction
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.functions;

import com.fasterxml.uuid.Generators;
import org.nrg.dicom.dicomedit.ScriptEvaluationException;
import org.nrg.dicom.mizer.variables.Value;

import java.math.BigInteger;
import java.util.*;

/**
 * Creates a one-way hash UID by first creating a Version 5 UUID (SHA-1 hash) from the provided string,
 * then converting that UUID to a UID.
 * Portions of this code are derived from dcm4che, an MPL 1.1-licensed open source project
 * hosted at http://sourceforge.net/projects/dcm4che.
 *
 * @author David Maffitt david.maffitt@wustl.edu { modifications for migration to DE5, antlr4. }
 * @author Kevin A. Archie karchie@wustl.edu
 * @author Gunter Zeilinger gunterze@gmail.com { original dcm4che implementation of UUID-to-UID conversion }
 *
 */
public class HashUIDScriptFunction extends ScriptFunction {

    public HashUIDScriptFunction() {
        super("hashUID", ScriptFunction.DEFAULT_NAMESPACE,"Usage: ", "Description: ");
    }

    @Override
    public Value execute(List<Value> values) throws ScriptEvaluationException {
        if( values.isEmpty()) {
            throw new ScriptEvaluationException("usage: hashUID[string-to-hash {, optional algorithm-name} ]");
        }
        return new Value( toUID(toUUID( values.get(0).asString())));
    }

    /**
     * UID root for UUIDs (Universally Unique Identifiers) generated as per Rec. ITU-T X.667 | ISO/IEC 9834-8.
     * @see <a href="http://www.oid-info.com/get/2.25">OID repository {joint-iso-itu-t(2) uuid(25)}</a>
     */
    public static final String UUID_ROOT = "2.25";

    /* (non-Javadoc)
     * @see org.dcm4che2.util.UIDUtils#doCreateUID(java.util.String)
     * @param uuid
     * @return UID derived from the provided UUID
     */
    private static String toUID(final UUID uuid) {
        final byte[] b17 = new byte[17];
        fill(b17, 1, uuid.getMostSignificantBits());
        fill(b17, 9, uuid.getLeastSignificantBits());
        return new StringBuilder(64).append(UUID_ROOT).append('.')
                .append(new BigInteger(b17)).toString();
    }

    /* (non-Javadoc)
     * @see org.dcm4che2.util.UIDUtils#fill(byte[], int, long)
     */
    private static void fill(byte[] bb, int off, long val) {
        for (int i = off, shift = 56; shift >= 0; i++, shift -= 8)
            bb[i] = (byte) (val >>> shift);
    }

    /**
     * Generates a Version 5 UUID from the provided string
     * @param s source string
     * @return Version 5 UUID
     */
    private static UUID toUUID(final String s) {
        return Generators.nameBasedGenerator().generate(s.getBytes());
    }
}
