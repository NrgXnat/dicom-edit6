package org.nrg.dicom.dicomedit;

import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.exceptions.ScriptVariableMismatchException;
import org.nrg.dicom.mizer.service.impl.MizerContextWithScript;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;

/**
 * ScriptApplicatorFactory
 */
public class ScriptApplicatorFactory {
    private DE6ScriptFactory _scriptFactory;

    public ScriptApplicatorFactory(DE6ScriptFactory scriptFactory) {
        this._scriptFactory = scriptFactory;
    }

    public RestrictedScriptApplicator create(MizerContextWithScript context) throws MizerException {
        try (InputStream input = context.getScriptInputStream()) {
            final RestrictedScriptApplicator applicator = new RestrictedScriptApplicator( _scriptFactory, input, context.ignoreRejection());

            for (final String name : applicator.getExternalVariableNames()) {
                final String value = (String) context.getElement(name);
                if (value == null) {
                    throw new ScriptVariableMismatchException("Missing value for script-required variable(s)", Collections.singletonList(name));
                } else {
                    applicator.setVariable(name, value);
                }
            }

            return applicator;
        }
        catch (IOException e) {
            throw new MizerException( e);
        }
    }

}
