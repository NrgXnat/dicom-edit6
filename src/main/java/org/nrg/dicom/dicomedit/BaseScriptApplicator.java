package org.nrg.dicom.dicomedit;

import org.nrg.anonscriptprovider.auth.impl.PermissiveScriptResourceAuthority;
import org.nrg.dicom.mizer.exceptions.MizerException;

import java.io.InputStream;

public class BaseScriptApplicator extends RestrictedScriptApplicator {
    public BaseScriptApplicator( InputStream in) throws MizerException {
        this( new DE6ScriptFactoryURL( new PermissiveScriptResourceAuthority()), in);
    }
    public BaseScriptApplicator( DE6ScriptFactory scriptFactory, InputStream in) throws MizerException {
        super(scriptFactory, in);
    }
    public BaseScriptApplicator( DE6Script script) {
        super( script);
    }
}
