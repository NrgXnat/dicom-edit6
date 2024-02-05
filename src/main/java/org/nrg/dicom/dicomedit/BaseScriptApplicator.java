package org.nrg.dicom.dicomedit;

import org.nrg.dicom.mizer.exceptions.MizerException;

import java.io.InputStream;

public class BaseScriptApplicator extends RestrictedScriptApplicator {
    public BaseScriptApplicator( InputStream in) throws MizerException {
        this( new DE6ScriptFactory(), in, false);
    }
    public BaseScriptApplicator( InputStream in, final boolean ignoreRejections) throws MizerException {
        this( new DE6ScriptFactory(), in, ignoreRejections);
    }
    public BaseScriptApplicator( DE6ScriptFactory scriptFactory, InputStream in, final boolean ignoreRejections) throws MizerException {
        super(scriptFactory, in, ignoreRejections);
    }
    public BaseScriptApplicator( DE6Script script, final boolean ignoreRejections) {
        super( script, ignoreRejections);
    }
}
